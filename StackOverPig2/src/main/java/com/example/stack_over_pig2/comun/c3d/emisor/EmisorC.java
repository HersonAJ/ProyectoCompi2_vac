package com.example.stack_over_pig2.comun.c3d.emisor;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaConReceptor;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaMetodo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoArreglo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoObjeto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.ReservaEstructura;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.CompararTexto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.Concatenar;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionUnaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.Conversion;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.CampoC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Traduce el ProgramaC3D a un unico archivo C con un solo main y funciones como etiquetas.
public class EmisorC {

    private static final String STACK = "stack";
    private static final String HEAP = "heap";
    private static final String P = "P";
    private static final String H = "H";

    private static final String T_DIR = "t_dir";
    private static final String T_IDX = "t_idx";
    private static final String T_BASE = "t_base";
    private static final String T_P = "t_p";
    private static final String T_ID = "t_id";
    private static final String T_CAD = "t_cad";
    private static final String T_CAR = "t_car";
    private static final String T_IZQ = "t_izq";
    private static final String T_DER = "t_der";
    private static final String T_C1 = "t_c1";
    private static final String T_C2 = "t_c2";

    private final StringBuilder out = new StringBuilder();
    private final Set<String> extras = new LinkedHashSet<>();
    private final Set<String> dVariables = new LinkedHashSet<>();

    private Map<String, FuncionC3D> funciones = new LinkedHashMap<>();
    private Map<String, EstructuraC3D> estructuras = new LinkedHashMap<>();
    private Map<String, ClaseC3D> clases = new LinkedHashMap<>();
    private Map<String, String> literalesTexto = new LinkedHashMap<>();
    private Map<String, Map<String, Integer>> offsetsLocales = new LinkedHashMap<>();

    private final Map<Object, Integer> idDeLlamada = new java.util.IdentityHashMap<>();
    private int siguienteIdRetorno = 1;
    private final Map<String, List<Integer>> idsDeFuncion = new LinkedHashMap<>();

    private int contadorEtiquetasAux = 1;

    // Punto de entrada: recorre el programa en varias pasadas y devuelve el C completo.
    public String emitir(ProgramaC3D programa) {
        for (FuncionC3D f : programa.funciones()) funciones.put(f.nombre(), f);
        for (EstructuraC3D e : programa.estructuras()) estructuras.put(e.nombre(), e);
        for (ClaseC3D c : programa.clases()) clases.put(c.nombre(), c);

        // Asigna un id de retorno a cada llamada para saber a donde volver.
        for (FuncionC3D f : programa.funciones()) {
            for (Cuarteta c : f.cuartetas()) {
                if (c instanceof Llamada ll) {
                    int id = siguienteIdRetorno++;
                    idDeLlamada.put(ll, id);
                    idsDeFuncion.computeIfAbsent(ll.funcion(), k -> new ArrayList<>()).add(id);
                } else if (c instanceof LlamadaMetodo lm) {
                    int id = siguienteIdRetorno++;
                    idDeLlamada.put(lm, id);
                    idsDeFuncion.computeIfAbsent(lm.funcion(), k -> new ArrayList<>()).add(id);
                } else if (c instanceof LlamadaConReceptor lcr) {
                    int id = siguienteIdRetorno++;
                    idDeLlamada.put(lcr, id);
                    idsDeFuncion.computeIfAbsent(lcr.metodo(), k -> new ArrayList<>()).add(id);
                }
            }
        }

        // Recolecta temporales, offsets por funcion y variables locales.
        Set<String> temporales = new LinkedHashSet<>();
        for (FuncionC3D f : programa.funciones()) {
            calcularOffsetsLocales(f);
            for (Cuarteta c : f.cuartetas()) {
                recolectarTemporales(c, temporales);
                recolectarDVariables(c);
            }
        }

        // Reserva en el heap los literales de texto.
        reservarLiteralesTexto(programa);

        // Auxiliares fijos que usan los bucles generados.
        extras.add(T_DIR);
        extras.add(T_IDX);
        extras.add(T_BASE);
        extras.add(T_P);
        extras.add(T_ID);
        extras.add(T_CAD);
        extras.add(T_CAR);
        extras.add(T_IZQ);
        extras.add(T_DER);
        extras.add(T_C1);
        extras.add(T_C2);
        extras.add("t_concat");
        extras.add("t_cmp");

        // Cabecera del archivo C.
        out.append("#include <stdio.h>\n\n");
        out.append("float ").append(STACK).append("[100000];\n");
        out.append("float ").append(HEAP).append("[100000];\n");
        out.append("float ").append(P).append(";\n");
        out.append("float ").append(H).append(";\n");

        // Declaraciones globales de temporales, auxiliares, direcciones y literales.
        if (!temporales.isEmpty()) {
            out.append("float ").append(String.join(", ", temporales)).append(";\n");
        }
        out.append("float ").append(String.join(", ", extras)).append(";\n");
        if (!dVariables.isEmpty()) {
            out.append("float ").append(String.join(", ", dVariables)).append(";\n");
        }
        if (!literalesTexto.isEmpty()) {
            out.append("float ").append(String.join(", ", literalesTexto.values())).append(";\n");
        }
        out.append("\n");

        // Un solo main: inicializa P y H, reserva literales, ejecuta el main de Pig,
        // y luego define cada funcion como etiqueta dentro del mismo main.
        out.append("int main() {\n");
        out.append("    ").append(P).append(" = 0;\n");
        out.append("    ").append(H).append(" = 0;\n");

        emitirReservaLiteralesTexto();

        FuncionC3D main = funciones.get("main");
        if (main != null) {
            for (Cuarteta c : main.cuartetas()) emitirCuarteta(c, main);
        }

        out.append("    goto FIN;\n\n");

        for (FuncionC3D f : programa.funciones()) {
            if ("main".equals(f.nombre())) continue;
            emitirFuncionComoEtiqueta(f);
        }

        out.append("  FIN:\n");
        out.append("    return 0;\n");
        out.append("}\n");

        return out.toString();
    }

    // Calcula el offset de cada variable local dentro del marco de la funcion.
    private void calcularOffsetsLocales(FuncionC3D f) {
        Map<String, Integer> offsets = new LinkedHashMap<>();
        boolean esMain = "main".equals(f.nombre());
        int idx = esMain ? 0 : 2 + f.parametros().size();
        for (Cuarteta c : f.cuartetas()) {
            for (Variable v : variablesDe(c)) {
                if (!offsets.containsKey(v.nombre())) {
                    offsets.put(v.nombre(), idx++);
                }
            }
        }
        offsetsLocales.put(f.nombre(), offsets);
    }

    // Devuelve las variables que aparecen en una cuarteta (para offsets y d_<nombre>).
    private List<Variable> variablesDe(Cuarteta c) {
        List<Variable> res = new ArrayList<>();
        if (c instanceof AsignacionVariable a) { addVar(res, a.destino()); addVar(res, a.valor()); }
        else if (c instanceof OperacionBinaria b) { addVar(res, b.destino()); addVar(res, b.izquierda()); addVar(res, b.derecha()); }
        else if (c instanceof OperacionUnaria u) { addVar(res, u.destino()); addVar(res, u.operando()); }
        else if (c instanceof Conversion conv) { addVar(res, conv.destino()); addVar(res, conv.fuente()); }
        else if (c instanceof Concatenar conc) { addVar(res, conc.destino()); addVar(res, conc.izquierda()); addVar(res, conc.derecha()); }
        else if (c instanceof CompararTexto cmp) { addVar(res, cmp.destino()); addVar(res, cmp.izquierda()); addVar(res, cmp.derecha()); }
        else if (c instanceof SaltoCondicional sc) { addVar(res, sc.izquierda()); addVar(res, sc.derecha()); }
        else if (c instanceof CargaElemento ce) { addVar(res, ce.destino()); addVar(res, ce.arreglo()); addVar(res, ce.indice()); }
        else if (c instanceof GuardaElemento ge) { addVar(res, ge.arreglo()); addVar(res, ge.indice()); addVar(res, ge.valor()); }
        else if (c instanceof CargaCampo cc) { addVar(res, cc.destino()); addVar(res, cc.objeto()); }
        else if (c instanceof GuardaCampo gc) { addVar(res, gc.objeto()); addVar(res, gc.valor()); }
        else if (c instanceof ImprimirConsola imp) { addVar(res, imp.valor()); }
        else if (c instanceof LeerConsola leer) { addVar(res, leer.destino()); }
        else if (c instanceof RetornoFuncion ret) { addVar(res, ret.valor()); }
        else if (c instanceof Llamada ll) { addVar(res, ll.destino()); for (Operando a : ll.argumentos()) addVar(res, a); }
        else if (c instanceof LlamadaMetodo lm) { addVar(res, lm.destino()); addVar(res, lm.receptor()); for (Operando a : lm.argumentos()) addVar(res, a); }
        else if (c instanceof LlamadaConReceptor lcr) {
            addVar(res, lcr.destino());
            addVar(res, lcr.receptor());
            for (Operando a : lcr.argumentos()) addVar(res, a);
        }
        else if (c instanceof NuevoArreglo na) { addVar(res, na.destino()); addVar(res, na.tamano()); }
        else if (c instanceof ReservaEstructura re) { addVar(res, re.destino()); }
        else if (c instanceof NuevoObjeto no) { addVar(res, no.destino()); }
        return res;
    }

    private void addVar(List<Variable> res, Operando op) {
        if (op instanceof Variable v) res.add(v);
    }

    // Recolecta los temporales para declararlos todos juntos al inicio.
    private void recolectarTemporales(Cuarteta c, Set<String> temporales) {
        for (Operando op : operandosDe(c)) {
            if (op instanceof Temporal t) temporales.add(t.texto());
        }
    }

    // Recolecta los d_<nombre> de cada variable (direcciones en el stack).
    private void recolectarDVariables(Cuarteta c) {
        for (Variable v : variablesDe(c)) dVariables.add("d_" + v.nombre());
    }

    // Devuelve todos los operandos de una cuarteta (para recolectar temporales y literales).
    private List<Operando> operandosDe(Cuarteta c) {
        List<Operando> res = new ArrayList<>();
        if (c instanceof AsignacionVariable a) { res.add(a.destino()); res.add(a.valor()); }
        else if (c instanceof OperacionBinaria b) { res.add(b.destino()); res.add(b.izquierda()); res.add(b.derecha()); }
        else if (c instanceof OperacionUnaria u) { res.add(u.destino()); res.add(u.operando()); }
        else if (c instanceof Conversion conv) { res.add(conv.destino()); res.add(conv.fuente()); }
        else if (c instanceof Concatenar conc) { res.add(conc.destino()); res.add(conc.izquierda()); res.add(conc.derecha()); }
        else if (c instanceof CompararTexto cmp) { res.add(cmp.destino()); res.add(cmp.izquierda()); res.add(cmp.derecha()); }
        else if (c instanceof SaltoCondicional sc) { res.add(sc.izquierda()); res.add(sc.derecha()); }
        else if (c instanceof CargaElemento ce) { res.add(ce.destino()); res.add(ce.arreglo()); res.add(ce.indice()); }
        else if (c instanceof GuardaElemento ge) { res.add(ge.arreglo()); res.add(ge.indice()); res.add(ge.valor()); }
        else if (c instanceof CargaCampo cc) { res.add(cc.destino()); res.add(cc.objeto()); }
        else if (c instanceof GuardaCampo gc) { res.add(gc.objeto()); res.add(gc.valor()); }
        else if (c instanceof ImprimirConsola imp) { res.add(imp.valor()); }
        else if (c instanceof LeerConsola leer) { res.add(leer.destino()); }
        else if (c instanceof RetornoFuncion ret) { res.add(ret.valor()); }
        else if (c instanceof Llamada ll) { res.add(ll.destino()); res.addAll(ll.argumentos()); }
        else if (c instanceof LlamadaMetodo lm) { res.add(lm.destino()); res.add(lm.receptor()); res.addAll(lm.argumentos()); }
        else if (c instanceof LlamadaConReceptor lcr) {
            res.add(lcr.destino());
            res.add(lcr.receptor());
            res.addAll(lcr.argumentos());
        }
        else if (c instanceof NuevoArreglo na) { res.add(na.destino()); res.add(na.tamano()); }
        else if (c instanceof ReservaEstructura re) { res.add(re.destino()); }
        else if (c instanceof NuevoObjeto no) { res.add(no.destino()); }
        return res;
    }

    // Cada texto distinto recibe un nombre lit_tN para reservarlo en el heap.
    private void reservarLiteralesTexto(ProgramaC3D programa) {
        Set<String> textos = new LinkedHashSet<>();
        for (FuncionC3D f : programa.funciones()) {
            for (Cuarteta c : f.cuartetas()) {
                for (Operando op : operandosDe(c)) {
                    if (op instanceof Literal lit && TiposCanonicos.TEXTO.equals(lit.tipo())) {
                        textos.add(String.valueOf(lit.valor()));
                    }
                }
            }
        }
        int n = 0;
        for (String texto : textos) literalesTexto.put(texto, "lit_t" + n++);
    }

    // Emite una funcion como etiqueta dentro del main, seguida de su etiqueta de fin
    // y del dispatch que devuelve el control a la llamada correspondiente.
    private void emitirFuncionComoEtiqueta(FuncionC3D f) {
        String etiquetaFin = f.nombre() + "_fin";

        out.append("  ").append(f.nombre()).append(":\n");
        for (Cuarteta c : f.cuartetas()) emitirCuarteta(c, f);
        out.append("  ").append(etiquetaFin).append(":\n");
        emitirDispatchRetorno(f);
        out.append("\n");
    }

    // Reserva cada literal de texto en el heap y guarda su direccion en lit_tN.
    private void emitirReservaLiteralesTexto() {
        if (literalesTexto.isEmpty()) return;
        for (Map.Entry<String, String> e : literalesTexto.entrySet()) {
            String texto = e.getKey();
            String temp = e.getValue();
            out.append("    ").append(temp).append(" = ").append(H).append(";\n");
            for (char ch : texto.toCharArray()) {
                out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append((int) ch).append(";\n");
                out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
            }
            out.append("    ").append(HEAP).append("[(int)").append(H).append("] = -1;\n");
            out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        }
    }

    // Lee el id de retorno y salta al punto correcto segun el id.
    private void emitirDispatchRetorno(FuncionC3D f) {
        List<Integer> ids = idsDeFuncion.getOrDefault(f.nombre(), List.of());
        if (ids.isEmpty()) {
            out.append("    goto FIN;\n");
            return;
        }
        out.append("    ").append(T_ID).append(" = ").append(STACK).append("[(int)(").append(P).append(" + 1)];\n");
        for (int id : ids) {
            out.append("    if (").append(T_ID).append(" == ").append(id).append(") goto retorno_")
                    .append(f.nombre()).append("_").append(id).append(";\n");
        }
        out.append("    goto FIN;\n");
    }

    // Reparte cada cuarteta a su emisor especifico.
    private void emitirCuarteta(Cuarteta c, FuncionC3D f) {
        if (c instanceof AsignacionVariable a) emitirAsignacion(a, f);
        else if (c instanceof OperacionBinaria b) emitirBinaria(b, f);
        else if (c instanceof OperacionUnaria u) emitirUnaria(u, f);
        else if (c instanceof Conversion conv) emitirConversion(conv, f);
        else if (c instanceof Concatenar conc) emitirConcatenar(conc, f);
        else if (c instanceof CompararTexto cmp) emitirCompararTexto(cmp, f);
        else if (c instanceof Etiqueta et) out.append("  L").append(et.numero()).append(":\n");
        else if (c instanceof Salto s) out.append("    goto L").append(s.etiqueta()).append(";\n");
        else if (c instanceof SaltoCondicional sc) emitirSaltoCondicional(sc, f);
        else if (c instanceof CargaElemento ce) emitirCargaElemento(ce, f);
        else if (c instanceof GuardaElemento ge) emitirGuardaElemento(ge, f);
        else if (c instanceof CargaCampo cc) emitirCargaCampo(cc, f);
        else if (c instanceof GuardaCampo gc) emitirGuardaCampo(gc, f);
        else if (c instanceof NuevoArreglo na) emitirNuevoArreglo(na, f);
        else if (c instanceof ReservaEstructura re) emitirReservaEstructura(re, f);
        else if (c instanceof NuevoObjeto no) emitirNuevoObjeto(no, f);
        else if (c instanceof Llamada ll) emitirLlamada(ll, f);
        else if (c instanceof LlamadaMetodo lm) emitirLlamadaMetodo(lm, f);
        else if (c instanceof LlamadaConReceptor lcr) emitirLlamadaConReceptor(lcr, f);
        else if (c instanceof ImprimirConsola imp) emitirImprimir(imp, f);
        else if (c instanceof LeerConsola leer) emitirLeer(leer, f);
        else if (c instanceof RetornoFuncion ret) emitirRetorno(ret, f);
    }

    // Asignacion a variable o temporal.
    private void emitirAsignacion(AsignacionVariable a, FuncionC3D f) {
        if (a.destino() instanceof Variable v) {
            int offset = offsetDe(v, f);
            String d = "d_" + v.nombre();
            out.append("    ").append(d).append(" = ").append(P).append(" + ").append(offset).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(d).append("] = ")
                    .append(expr(a.valor(), f)).append(";\n");
        } else if (a.destino() instanceof Temporal t) {
            out.append("    ").append(t.texto()).append(" = ").append(expr(a.valor(), f)).append(";\n");
        }
    }

    // Asignacion generica usada por los emisores de operaciones.
    private void emitirAsignacionA(Operando destino, String exprValor, FuncionC3D f) {
        if (destino instanceof Variable v) {
            int offset = offsetDe(v, f);
            String d = "d_" + v.nombre();
            out.append("    ").append(d).append(" = ").append(P).append(" + ").append(offset).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(d).append("] = ")
                    .append(exprValor).append(";\n");
        } else if (destino instanceof Temporal t) {
            out.append("    ").append(t.texto()).append(" = ").append(exprValor).append(";\n");
        }
    }

    private void emitirBinaria(OperacionBinaria b, FuncionC3D f) {
        String izq = expr(b.izquierda(), f);
        String der = expr(b.derecha(), f);
        if ("%".equals(b.operador())) {
            izq = "(int)(" + izq + ")";
            der = "(int)(" + der + ")";
        }
        String exprValor = izq + " " + b.operador() + " " + der;
        emitirAsignacionA(b.destino(), exprValor, f);
    }

    private void emitirUnaria(OperacionUnaria u, FuncionC3D f) {
        String exprValor = u.operador() + expr(u.operando(), f);
        emitirAsignacionA(u.destino(), exprValor, f);
    }

    private void emitirConversion(Conversion c, FuncionC3D f) {
        String exprValor = "(" + tipoC(c.destino().tipo()) + ") " + expr(c.fuente(), f);
        emitirAsignacionA(c.destino(), exprValor, f);
    }

    // Concatenacion de textos con un bucle inline que recorre ambos en el heap.
    private void emitirConcatenar(Concatenar c, FuncionC3D f) {
        int n = contadorEtiquetasAux++;
        String tDest = "t_concat";
        out.append("    ").append(tDest).append(" = ").append(H).append(";\n");
        out.append("    ").append(T_IZQ).append(" = ").append(expr(c.izquierda(), f)).append(";\n");
        out.append("  L_concat_izq_").append(n).append(":\n");
        out.append("    ").append(T_CAR).append(" = ").append(HEAP).append("[(int)").append(T_IZQ).append("];\n");
        out.append("    if (").append(T_CAR).append(" == -1) goto L_concat_izq_fin_").append(n).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append(T_CAR).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        out.append("    ").append(T_IZQ).append(" = ").append(T_IZQ).append(" + 1;\n");
        out.append("    goto L_concat_izq_").append(n).append(";\n");
        out.append("  L_concat_izq_fin_").append(n).append(":\n");
        out.append("    ").append(T_DER).append(" = ").append(expr(c.derecha(), f)).append(";\n");
        out.append("  L_concat_der_").append(n).append(":\n");
        out.append("    ").append(T_CAR).append(" = ").append(HEAP).append("[(int)").append(T_DER).append("];\n");
        out.append("    if (").append(T_CAR).append(" == -1) goto L_concat_der_fin_").append(n).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append(T_CAR).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        out.append("    ").append(T_DER).append(" = ").append(T_DER).append(" + 1;\n");
        out.append("    goto L_concat_der_").append(n).append(";\n");
        out.append("  L_concat_der_fin_").append(n).append(":\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = -1;\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        emitirAsignacionA(c.destino(), tDest, f);
    }

    // Comparacion de textos con un bucle inline que recorre ambos en el heap.
    private void emitirCompararTexto(CompararTexto c, FuncionC3D f) {
        int n = contadorEtiquetasAux++;
        String tCmp = "t_cmp";
        out.append("    ").append(T_IZQ).append(" = ").append(expr(c.izquierda(), f)).append(";\n");
        out.append("    ").append(T_DER).append(" = ").append(expr(c.derecha(), f)).append(";\n");
        out.append("  L_cmp_").append(n).append(":\n");
        out.append("    ").append(T_C1).append(" = ").append(HEAP).append("[(int)").append(T_IZQ).append("];\n");
        out.append("    ").append(T_C2).append(" = ").append(HEAP).append("[(int)").append(T_DER).append("];\n");
        out.append("    if (").append(T_C1).append(" != ").append(T_C2).append(") goto L_cmp_no_").append(n).append(";\n");
        out.append("    if (").append(T_C1).append(" == -1) goto L_cmp_si_").append(n).append(";\n");
        out.append("    ").append(T_IZQ).append(" = ").append(T_IZQ).append(" + 1;\n");
        out.append("    ").append(T_DER).append(" = ").append(T_DER).append(" + 1;\n");
        out.append("    goto L_cmp_").append(n).append(";\n");
        out.append("  L_cmp_si_").append(n).append(":\n");
        out.append("    ").append(tCmp).append(" = 1;\n");
        out.append("    goto L_cmp_fin_").append(n).append(";\n");
        out.append("  L_cmp_no_").append(n).append(":\n");
        out.append("    ").append(tCmp).append(" = 0;\n");
        out.append("  L_cmp_fin_").append(n).append(":\n");
        emitirAsignacionA(c.destino(), tCmp, f);
    }

    // Reserva un arreglo en el heap: primero el tamano, luego los elementos.
    private void emitirNuevoArreglo(NuevoArreglo na, FuncionC3D f) {
        out.append("    ").append(T_DIR).append(" = ").append(H).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append(expr(na.tamano(), f)).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        if (na.destino() instanceof Variable v) {
            int offset = offsetDe(v, f);
            String d = "d_" + v.nombre();
            out.append("    ").append(d).append(" = ").append(P).append(" + ").append(offset).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(d).append("] = ").append(T_DIR).append(";\n");
        } else {
            out.append("    ").append(na.destino().texto()).append(" = ").append(T_DIR).append(";\n");
        }
        out.append("    ").append(H).append(" = ").append(H).append(" + ").append(expr(na.tamano(), f)).append(";\n");
    }

    private void emitirCargaElemento(CargaElemento ce, FuncionC3D f) {
        out.append("    ").append(T_IDX).append(" = ").append(expr(ce.indice(), f)).append(";\n");
        out.append("    ").append(T_DIR).append(" = ").append(expr(ce.arreglo(), f)).append(" + 1 + ").append(T_IDX).append(";\n");
        out.append("    ").append(ce.destino().texto()).append(" = ").append(HEAP).append("[(int)").append(T_DIR).append("];\n");
    }

    private void emitirGuardaElemento(GuardaElemento ge, FuncionC3D f) {
        out.append("    ").append(T_IDX).append(" = ").append(expr(ge.indice(), f)).append(";\n");
        out.append("    ").append(T_DIR).append(" = ").append(expr(ge.arreglo(), f)).append(" + 1 + ").append(T_IDX).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(T_DIR).append("] = ").append(expr(ge.valor(), f)).append(";\n");
    }

    // Carga de campo: offset del campo dentro del objeto + direccion base del objeto.
    private void emitirCargaCampo(CargaCampo cc, FuncionC3D f) {
        out.append("    ").append(T_DIR).append(" = ").append(expr(cc.objeto(), f)).append(" + ").append(offsetCampo(cc.objeto().tipo(), cc.campo())).append(";\n");
        out.append("    ").append(cc.destino().texto()).append(" = ").append(HEAP).append("[(int)").append(T_DIR).append("];\n");
    }

    private void emitirGuardaCampo(GuardaCampo gc, FuncionC3D f) {
        out.append("    ").append(T_DIR).append(" = ").append(expr(gc.objeto(), f)).append(" + ").append(offsetCampo(gc.objeto().tipo(), gc.campo())).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(T_DIR).append("] = ").append(expr(gc.valor(), f)).append(";\n");
    }

    // Offset de un campo dentro de una estructura o clase (con herencia).
    private int offsetCampo(String tipo, String campo) {
        EstructuraC3D e = estructuras.get(tipo);
        if (e != null) {
            int off = 0;
            for (CampoC3D c : e.campos()) {
                if (c.nombre().equals(campo)) return off;
                off += c.tipo().endsWith("[]") ? (c.tamano() > 0 ? c.tamano() + 1 : 1) : 1;
            }
        }
        ClaseC3D cl = clases.get(tipo);
        if (cl != null) return offsetCampoEnClase(cl, campo);
        return 0;
    }

    private int offsetCampoEnClase(ClaseC3D clase, String campo) {
        if (clase.padre() != null) {
            ClaseC3D padre = clases.get(clase.padre());
            if (padre != null) {
                int enPadre = offsetCampoEnClase(padre, campo);
                if (enPadre >= 0) return enPadre;
            }
        }
        int off = tamanoAtributos(clase.padre());
        for (CampoC3D c : clase.atributos()) {
            if (c.nombre().equals(campo)) return off;
            off += c.tipo().endsWith("[]") ? (c.tamano() > 0 ? c.tamano() + 1 : 1) : 1;
        }
        return -1;
    }

    private int tamanoAtributos(String claseNombre) {
        if (claseNombre == null) return 0;
        ClaseC3D cl = clases.get(claseNombre);
        if (cl == null) return 0;
        int tam = 0;
        if (cl.padre() != null) tam += tamanoAtributos(cl.padre());
        for (CampoC3D c : cl.atributos()) {
            tam += c.tipo().endsWith("[]") ? (c.tamano() > 0 ? c.tamano() + 1 : 1) : 1;
        }
        return tam;
    }

    // Reserva el espacio de una estructura en el heap (todos los campos en cero).
    private void emitirReservaEstructura(ReservaEstructura re, FuncionC3D f) {
        EstructuraC3D e = estructuras.get(re.estructura());
        int tam = 0;
        if (e != null) {
            for (CampoC3D c : e.campos()) {
                tam += c.tipo().endsWith("[]") ? (c.tamano() > 0 ? c.tamano() + 1 : 1) : 1;
            }
        }
        if (tam == 0) tam = 1;
        out.append("    ").append(T_DIR).append(" = ").append(H).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + ").append(tam).append(";\n");
        if (re.destino() instanceof Variable v) {
            int offset = offsetDe(v, f);
            String d = "d_" + v.nombre();
            out.append("    ").append(d).append(" = ").append(P).append(" + ").append(offset).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(d).append("] = ").append(T_DIR).append(";\n");
        } else {
            out.append("    ").append(re.destino().texto()).append(" = ").append(T_DIR).append(";\n");
        }
    }

    // Reserva un objeto de una clase en el heap: tamano de todos sus atributos.
    private void emitirNuevoObjeto(NuevoObjeto no, FuncionC3D f) {
        ClaseC3D clase = clases.get(no.clase());
        if (clase == null) {
            return;
        }
        int tam = tamanoObjeto(clase);
        out.append("    ").append(T_DIR).append(" = ").append(H).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + ").append(tam).append(";\n");
        if (no.destino() instanceof Variable v) {
            int offset = offsetDe(v, f);
            String d = "d_" + v.nombre();
            out.append("    ").append(d).append(" = ").append(P).append(" + ").append(offset).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(d).append("] = ").append(T_DIR).append(";\n");
        } else {
            out.append("    ").append(no.destino().texto()).append(" = ").append(T_DIR).append(";\n");
        }
    }

    private int tamanoObjeto(ClaseC3D clase) {
        int tam = 0;
        if (clase.padre() != null) {
            ClaseC3D padre = clases.get(clase.padre());
            if (padre != null) tam += tamanoObjeto(padre);
        }
        for (CampoC3D c : clase.atributos()) {
            tam += c.tipo().endsWith("[]") ? (c.tamano() > 0 ? c.tamano() + 1 : 1) : 1;
        }
        return tam;
    }

    // Llamada a funcion: pasa argumentos en el marco nuevo, guarda el id de retorno
    // y salta a la etiqueta de la funcion.
    private void emitirLlamada(Llamada ll, FuncionC3D f) {
        FuncionC3D destino = funciones.get(ll.funcion());
        if (destino == null) {
            return;
        }
        int id = idDeLlamada.getOrDefault(ll, 0);
        String etRet = "retorno_" + ll.funcion() + "_" + id;
        int tamMarcoActual = tamanoMarco(f);

        List<Operando> args = ll.argumentos();
        for (int i = 0; i < args.size(); i++) {
            out.append("    ").append(T_BASE).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
            out.append("    ").append(T_P).append(" = ").append(T_BASE).append(" + ").append(2 + i).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(T_P).append("] = ").append(expr(args.get(i), f)).append(";\n");
        }
        out.append("    ").append(T_BASE).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
        out.append("    ").append(T_P).append(" = ").append(T_BASE).append(" + 1;\n");
        out.append("    ").append(STACK).append("[(int)").append(T_P).append("] = ").append(id).append(";\n");
        out.append("    ").append(P).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
        out.append("    goto ").append(ll.funcion()).append(";\n");
        out.append("  ").append(etRet).append(":\n");
        if (ll.destino() != null) {
            out.append("    ").append(ll.destino().texto()).append(" = ").append(STACK).append("[(int)").append(P).append("];\n");
        }
        out.append("    ").append(P).append(" = ").append(P).append(" - ").append(tamMarcoActual).append(";\n");
    }

    // Llamada a metodo: el receptor va en el marco nuevo, seguido de los argumentos.
    private void emitirLlamadaMetodo(LlamadaMetodo lm, FuncionC3D f) {
        FuncionC3D destino = funciones.get(lm.funcion());
        if (destino == null) {
            return;
        }
        int id = idDeLlamada.getOrDefault(lm, 0);
        String etRet = "retorno_" + lm.funcion() + "_" + id;
        int tamMarcoActual = tamanoMarco(f);

        out.append("    ").append(T_BASE).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
        out.append("    ").append(T_P).append(" = ").append(T_BASE).append(" + 2;\n");
        out.append("    ").append(STACK).append("[(int)").append(T_P).append("] = ").append(expr(lm.receptor(), f)).append(";\n");

        List<Operando> args = lm.argumentos();
        for (int i = 0; i < args.size(); i++) {
            out.append("    ").append(T_BASE).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
            out.append("    ").append(T_P).append(" = ").append(T_BASE).append(" + ").append(3 + i).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(T_P).append("] = ").append(expr(args.get(i), f)).append(";\n");
        }

        out.append("    ").append(T_BASE).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
        out.append("    ").append(T_P).append(" = ").append(T_BASE).append(" + 1;\n");
        out.append("    ").append(STACK).append("[(int)").append(T_P).append("] = ").append(id).append(";\n");
        out.append("    ").append(P).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
        out.append("    goto ").append(lm.funcion()).append(";\n");
        out.append("  ").append(etRet).append(":\n");

        if (lm.destino() != null) {
            out.append("    ").append(lm.destino().texto()).append(" = ").append(STACK).append("[(int)").append(P).append("];\n");
        }
        out.append("    ").append(P).append(" = ").append(P).append(" - ").append(tamMarcoActual).append(";\n");
    }

    // Llamada virtual con receptor: mismo protocolo que LlamadaMetodo.
    private void emitirLlamadaConReceptor(LlamadaConReceptor lcr, FuncionC3D f) {
        FuncionC3D destino = funciones.get(lcr.metodo());
        if (destino == null) {
            return;
        }
        int id = idDeLlamada.getOrDefault(lcr, 0);
        String etRet = "retorno_" + lcr.metodo() + "_" + id;
        int tamMarcoActual = tamanoMarco(f);

        out.append("    ").append(T_BASE).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
        out.append("    ").append(T_P).append(" = ").append(T_BASE).append(" + 2;\n");
        out.append("    ").append(STACK).append("[(int)").append(T_P).append("] = ").append(expr(lcr.receptor(), f)).append(";\n");

        List<Operando> args = lcr.argumentos();
        for (int i = 0; i < args.size(); i++) {
            out.append("    ").append(T_BASE).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
            out.append("    ").append(T_P).append(" = ").append(T_BASE).append(" + ").append(3 + i).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(T_P).append("] = ").append(expr(args.get(i), f)).append(";\n");
        }

        out.append("    ").append(T_BASE).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
        out.append("    ").append(T_P).append(" = ").append(T_BASE).append(" + 1;\n");
        out.append("    ").append(STACK).append("[(int)").append(T_P).append("] = ").append(id).append(";\n");

        out.append("    ").append(P).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
        out.append("    goto ").append(lcr.metodo()).append(";\n");
        out.append("  ").append(etRet).append(":\n");

        if (lcr.destino() != null) {
            out.append("    ").append(lcr.destino().texto()).append(" = ").append(STACK).append("[(int)").append(P).append("];\n");
        }
        out.append("    ").append(P).append(" = ").append(P).append(" - ").append(tamMarcoActual).append(";\n");
    }

    // Tamano del marco de una funcion: parametros + locales.
    private int tamanoMarco(FuncionC3D f) {
        boolean esMain = "main".equals(f.nombre());
        int base = esMain ? 0 : 2 + f.parametros().size();
        Map<String, Integer> offsets = offsetsLocales.getOrDefault(f.nombre(), Map.of());
        int max = base;
        for (int v : offsets.values()) if (v >= max) max = v + 1;
        return max;
    }

    // Imprime un valor (texto, decimal, caracter o entero), con salto de linea opcional.
    private void emitirImprimir(ImprimirConsola imp, FuncionC3D f) {
        Operando valor = imp.valor();
        String tipo = valor.tipo();
        if (TiposCanonicos.TEXTO.equals(tipo)) {
            int n = contadorEtiquetasAux++;
            out.append("    ").append(T_CAD).append(" = ").append(expr(valor, f)).append(";\n");
            out.append("  L_imp_").append(n).append(":\n");
            out.append("    ").append(T_CAR).append(" = ").append(HEAP).append("[(int)").append(T_CAD).append("];\n");
            out.append("    if (").append(T_CAR).append(" == -1) goto L_imp_fin_").append(n).append(";\n");
            out.append("    printf(\"%c\", (char)").append(T_CAR).append(");\n");
            out.append("    ").append(T_CAD).append(" = ").append(T_CAD).append(" + 1;\n");
            out.append("    goto L_imp_").append(n).append(";\n");
            out.append("  L_imp_fin_").append(n).append(":\n");
        } else if (TiposCanonicos.DECIMAL.equals(tipo)) {
            out.append("    printf(\"%f\", ").append(expr(valor, f)).append(");\n");
        } else if (TiposCanonicos.CARACTER.equals(tipo)) {
            out.append("    printf(\"%c\", (char)").append(expr(valor, f)).append(");\n");
        } else {
            out.append("    printf(\"%d\", (int)").append(expr(valor, f)).append(");\n");
        }
        if (imp.saltoDeLinea()) out.append("    printf(\"%c\", 10);\n");
    }

    // Lee de consola y guarda en una variable local.
    private void emitirLeer(LeerConsola leer, FuncionC3D f) {
        if (leer.destino() instanceof Variable v) {
            int offset = offsetDe(v, f);
            out.append("    ").append(T_DIR).append(" = ").append(P).append(" + ").append(offset).append(";\n");
            if (TiposCanonicos.DECIMAL.equals(v.tipo())) {
                out.append("    scanf(\"%f\", &").append(STACK).append("[(int)").append(T_DIR).append("]);\n");
            } else if (TiposCanonicos.CARACTER.equals(v.tipo())) {
                out.append("    scanf(\"%c\", &").append(STACK).append("[(int)").append(T_DIR).append("]);\n");
            } else {
                out.append("    scanf(\"%d\", &").append(STACK).append("[(int)").append(T_DIR).append("]);\n");
            }
        }
    }

    // Salto condicional: if (izq op der) goto L<etiqueta>.
    private void emitirSaltoCondicional(SaltoCondicional sc, FuncionC3D f) {
        out.append("    if (").append(expr(sc.izquierda(), f)).append(" ").append(sc.operador()).append(" ")
                .append(expr(sc.derecha(), f)).append(") goto L").append(sc.etiqueta()).append(";\n");
    }

    // Retorno: guarda el valor en stack[P] y salta al fin de la funcion.
    private void emitirRetorno(RetornoFuncion ret, FuncionC3D f) {
        if (ret.valor() != null) {
            out.append("    ").append(STACK).append("[(int)").append(P).append("] = ")
                    .append(expr(ret.valor(), f)).append(";\n");
        }
        out.append("    goto ").append(f.nombre()).append("_fin;\n");
    }

    // Convierte un operando a una expresion C (literal, temporal o acceso a stack).
    private String expr(Operando op, FuncionC3D f) {
        if (op instanceof Literal lit) {
            if (TiposCanonicos.TEXTO.equals(lit.tipo())) {
                String dir = literalesTexto.get(String.valueOf(lit.valor()));
                return dir != null ? dir : "0";
            }
            if (TiposCanonicos.CARACTER.equals(lit.tipo())) {
                return "(int)'" + lit.valor() + "'";
            }
            if (TiposCanonicos.BOOLEANO.equals(lit.tipo())) {
                return Boolean.TRUE.equals(lit.valor()) ? "1" : "0";
            }
            if (TiposCanonicos.NULO.equals(lit.tipo())) {
                return "0";
            }
            return String.valueOf(lit.valor());
        }
        if (op instanceof Temporal t) return t.texto();
        if (op instanceof Variable v) {
            int offset = offsetDe(v, f);
            return STACK + "[(int)(" + P + " + " + offset + ")]";
        }
        return op.texto();
    }

    // Offset de una variable local o parametro dentro del marco de la funcion.
    private int offsetDe(Variable v, FuncionC3D f) {
        boolean esMain = "main".equals(f.nombre());
        if (!esMain) {
            for (int i = 0; i < f.parametros().size(); i++) {
                if (f.parametros().get(i).nombre().equals(v.nombre())) {
                    return 2 + i;
                }
            }
        }
        Map<String, Integer> offsets = offsetsLocales.getOrDefault(f.nombre(), Map.of());
        return offsets.getOrDefault(v.nombre(), 0);
    }

    // Tipo C equivalente para un tipo canonico.
    private String tipoC(String tipo) {
        if (tipo == null) return "float";
        return switch (tipo) {
            case TiposCanonicos.ENTERO -> "int";
            case TiposCanonicos.DECIMAL -> "float";
            case TiposCanonicos.CARACTER -> "char";
            case TiposCanonicos.BOOLEANO -> "int";
            case TiposCanonicos.TEXTO -> "float";
            case TiposCanonicos.VACIO -> "void";
            case TiposCanonicos.NULO -> "float";
            default -> "float";
        };
    }
}