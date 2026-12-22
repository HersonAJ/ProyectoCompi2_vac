package com.example.stack_over_pig2.comun.c3d.emisor;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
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
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ParametroC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EmisorC {

    private static final String STACK = "stack";
    private static final String HEAP = "heap";
    private static final String P = "P";
    private static final String H = "H";

    // Auxiliares con nombres fijos (declarados una vez en la cabecera)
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
    private final Set<String> dVariables = new LinkedHashSet<>();   // d_<nombre> de cada variable local

    private Map<String, FuncionC3D> funciones = new LinkedHashMap<>();
    private Map<String, EstructuraC3D> estructuras = new LinkedHashMap<>();
    private Map<String, String> literalesTexto = new LinkedHashMap<>();
    private Map<String, Map<String, Integer>> offsetsLocales = new LinkedHashMap<>();

    private final Map<Llamada, Integer> idDeLlamada = new HashMap<>();
    private int siguienteIdRetorno = 1;
    private final Map<String, List<Integer>> idsDeFuncion = new LinkedHashMap<>();

    public String emitir(ProgramaC3D programa) {
        for (FuncionC3D f : programa.funciones()) funciones.put(f.nombre(), f);
        for (EstructuraC3D e : programa.estructuras()) estructuras.put(e.nombre(), e);

        // 1. Pre-asignar ids de retorno
        for (FuncionC3D f : programa.funciones()) {
            for (Cuarteta c : f.cuartetas()) {
                if (c instanceof Llamada ll) {
                    int id = siguienteIdRetorno++;
                    idDeLlamada.put(ll, id);
                    idsDeFuncion.computeIfAbsent(ll.funcion(), k -> new ArrayList<>()).add(id);
                }
            }
        }

        // 2. Recolectar temporales de las cuartetas, offsets y d_<nombre>
        Set<String> temporales = new LinkedHashSet<>();
        for (FuncionC3D f : programa.funciones()) {
            calcularOffsetsLocales(f);
            for (Cuarteta c : f.cuartetas()) {
                recolectarTemporales(c, temporales);
                recolectarDVariables(c);
            }
        }

        // 3. Reservar literales de texto (no añadir a extras: se declaran en su bloque)
        reservarLiteralesTexto(programa);

        // 4. Declarar auxiliares fijos (si se usan) y d_<nombre>
        // Los auxiliares fijos se declaran siempre (es más simple y no hace daño)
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

        // 5. Cabecera
        out.append("#include <stdio.h>\n\n");
        out.append("float ").append(STACK).append("[100000];\n");
        out.append("float ").append(HEAP).append("[100000];\n");
        out.append("float ").append(P).append(";\n");
        out.append("float ").append(H).append(";\n");

        // 6. Declarar temporales
        if (!temporales.isEmpty()) {
            out.append("float ").append(String.join(", ", temporales)).append(";\n");
        }
        // 7. Declarar auxiliares fijos
        out.append("float ").append(String.join(", ", extras)).append(";\n");
        // 8. Declarar d_<nombre>
        if (!dVariables.isEmpty()) {
            out.append("float ").append(String.join(", ", dVariables)).append(";\n");
        }
        // 9. Declarar literales de texto
        if (!literalesTexto.isEmpty()) {
            out.append("float ").append(String.join(", ", literalesTexto.values())).append(";\n");
        }
        out.append("\n");

        // 10. Emitir cada funcion
        for (FuncionC3D f : programa.funciones()) {
            emitirFuncion(f);
        }

        return out.toString();
    }

    // ---------- RECOLECCION ----------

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
        else if (c instanceof NuevoArreglo na) { addVar(res, na.destino()); addVar(res, na.tamano()); }
        else if (c instanceof ReservaEstructura re) { addVar(res, re.destino()); }
        else if (c instanceof NuevoObjeto no) { addVar(res, no.destino()); }
        return res;
    }

    private void addVar(List<Variable> res, Operando op) {
        if (op instanceof Variable v) res.add(v);
    }

    private void recolectarTemporales(Cuarteta c, Set<String> temporales) {
        for (Operando op : operandosDe(c)) {
            if (op instanceof Temporal t) temporales.add(t.texto());
        }
    }

    private void recolectarDVariables(Cuarteta c) {
        for (Variable v : variablesDe(c)) {
            dVariables.add("d_" + v.nombre());
        }
    }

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
        else if (c instanceof NuevoArreglo na) { res.add(na.destino()); res.add(na.tamano()); }
        else if (c instanceof ReservaEstructura re) { res.add(re.destino()); }
        else if (c instanceof NuevoObjeto no) { res.add(no.destino()); }
        return res;
    }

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
        for (String texto : textos) {
            literalesTexto.put(texto, "lit_t" + n++);
        }
    }

    // ---------- FUNCIONES ----------

    private void emitirFuncion(FuncionC3D f) {
        boolean esMain = "main".equals(f.nombre());
        String etiquetaFin = esMain ? "FIN" : f.nombre() + "_fin";

        if (esMain) {
            out.append("int main() {\n");
            out.append("    ").append(P).append(" = 0;\n");
            out.append("    ").append(H).append(" = 0;\n");
            emitirReservaLiteralesTexto();
        } else {
            out.append("void ").append(f.nombre()).append("() {\n");
        }

        for (Cuarteta c : f.cuartetas()) emitirCuarteta(c, f);

        out.append("  ").append(etiquetaFin).append(":\n");
        if (!esMain) emitirDispatchRetorno(f);
        out.append(esMain ? "    return 0;\n" : "    return;\n");
        out.append("}\n\n");
    }

    private void emitirReservaLiteralesTexto() {
        if (literalesTexto.isEmpty()) return;
        out.append("    // --- reserva de literales de texto en el heap ---\n");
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
        out.append("    // --- fin reserva de literales ---\n");
    }

    private void emitirDispatchRetorno(FuncionC3D f) {
        List<Integer> ids = idsDeFuncion.getOrDefault(f.nombre(), List.of());
        if (ids.isEmpty()) return;
        out.append("    ").append(T_ID).append(" = ").append(STACK).append("[(int)(").append(P).append(" + 1)];\n");
        for (int id : ids) {
            out.append("    if (").append(T_ID).append(" == ").append(id).append(") goto retorno_")
                    .append(f.nombre()).append("_").append(id).append(";\n");
        }
        out.append("    goto FIN;\n");
    }

    // ---------- CUARTETAS ----------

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
        else if (c instanceof ImprimirConsola imp) emitirImprimir(imp, f);
        else if (c instanceof LeerConsola leer) emitirLeer(leer, f);
        else if (c instanceof RetornoFuncion ret) emitirRetorno(ret, f);
        else out.append("    // TODO emisor C: ").append(c.getClass().getSimpleName()).append("\n");
    }

    // ---------- ASIGNACION ----------

    private void emitirAsignacion(AsignacionVariable a, FuncionC3D f) {
        if (a.destino() instanceof Variable v) {
            int offset = offsetDe(v, f);
            String d = "d_" + v.nombre();
            out.append("    ").append(d).append(" = ").append(P).append(" + ").append(offset).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(d).append("] = ")
                    .append(expr(a.valor(), f)).append(";\n");
        } else if (a.destino() instanceof Temporal t) {
            out.append("    ").append(t.texto()).append(" = ").append(expr(a.valor(), f)).append(";\n");
        } else {
            out.append("    // TODO asignacion a ").append(a.destino().getClass().getSimpleName()).append("\n");
        }
    }

    // ---------- OPERACIONES ----------

    private void emitirBinaria(OperacionBinaria b, FuncionC3D f) {
        out.append("    ").append(b.destino().texto()).append(" = ")
                .append(expr(b.izquierda(), f)).append(" ").append(b.operador()).append(" ")
                .append(expr(b.derecha(), f)).append(";\n");
    }

    private void emitirUnaria(OperacionUnaria u, FuncionC3D f) {
        out.append("    ").append(u.destino().texto()).append(" = ")
                .append(u.operador()).append(expr(u.operando(), f)).append(";\n");
    }

    private void emitirConversion(Conversion c, FuncionC3D f) {
        out.append("    ").append(c.destino().texto()).append(" = (")
                .append(tipoC(c.destino().tipo())).append(") ")
                .append(expr(c.fuente(), f)).append(";\n");
    }

    // ---------- CONCATENAR ----------

    private void emitirConcatenar(Concatenar c, FuncionC3D f) {
        String tDest = c.destino().texto();
        out.append("    // --- concatenar textos (bucle inline) ---\n");
        out.append("    ").append(tDest).append(" = ").append(H).append(";\n");
        out.append("    ").append(T_IZQ).append(" = ").append(expr(c.izquierda(), f)).append(";\n");
        out.append("  L_concat_izq:\n");
        out.append("    ").append(T_CAR).append(" = ").append(HEAP).append("[(int)").append(T_IZQ).append("];\n");
        out.append("    if (").append(T_CAR).append(" == -1) goto L_concat_izq_fin;\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append(T_CAR).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        out.append("    ").append(T_IZQ).append(" = ").append(T_IZQ).append(" + 1;\n");
        out.append("    goto L_concat_izq;\n");
        out.append("  L_concat_izq_fin:\n");
        out.append("    ").append(T_DER).append(" = ").append(expr(c.derecha(), f)).append(";\n");
        out.append("  L_concat_der:\n");
        out.append("    ").append(T_CAR).append(" = ").append(HEAP).append("[(int)").append(T_DER).append("];\n");
        out.append("    if (").append(T_CAR).append(" == -1) goto L_concat_der_fin;\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append(T_CAR).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        out.append("    ").append(T_DER).append(" = ").append(T_DER).append(" + 1;\n");
        out.append("    goto L_concat_der;\n");
        out.append("  L_concat_der_fin:\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = -1;\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        out.append("    // --- fin concatenar ---\n");
    }

    // ---------- COMPARAR TEXTO ----------

    private void emitirCompararTexto(CompararTexto c, FuncionC3D f) {
        out.append("    // --- comparar textos (bucle inline) ---\n");
        out.append("    ").append(T_IZQ).append(" = ").append(expr(c.izquierda(), f)).append(";\n");
        out.append("    ").append(T_DER).append(" = ").append(expr(c.derecha(), f)).append(";\n");
        out.append("  L_cmp:\n");
        out.append("    ").append(T_C1).append(" = ").append(HEAP).append("[(int)").append(T_IZQ).append("];\n");
        out.append("    ").append(T_C2).append(" = ").append(HEAP).append("[(int)").append(T_DER).append("];\n");
        out.append("    if (").append(T_C1).append(" != ").append(T_C2).append(") goto L_cmp_no;\n");
        out.append("    if (").append(T_C1).append(" == -1) goto L_cmp_si;\n");
        out.append("    ").append(T_IZQ).append(" = ").append(T_IZQ).append(" + 1;\n");
        out.append("    ").append(T_DER).append(" = ").append(T_DER).append(" + 1;\n");
        out.append("    goto L_cmp;\n");
        out.append("  L_cmp_si:\n");
        out.append("    ").append(c.destino().texto()).append(" = 1;\n");
        out.append("    goto L_cmp_fin;\n");
        out.append("  L_cmp_no:\n");
        out.append("    ").append(c.destino().texto()).append(" = 0;\n");
        out.append("  L_cmp_fin:\n");
        out.append("    // --- fin comparar ---\n");
    }

    // ---------- ARREGLOS ----------

    private void emitirNuevoArreglo(NuevoArreglo na, FuncionC3D f) {
        out.append("    // --- nuevo arreglo: encabezado con tamano + elementos ---\n");
        out.append("    ").append(T_DIR).append(" = ").append(H).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append(expr(na.tamano(), f)).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        // Guardar destino en stack si es Variable, o asignar directo si es Temporal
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

    // ---------- CAMPOS ----------

    private void emitirCargaCampo(CargaCampo cc, FuncionC3D f) {
        out.append("    ").append(T_DIR).append(" = ").append(expr(cc.objeto(), f)).append(" + ").append(offsetCampo(cc.objeto().tipo(), cc.campo())).append(";\n");
        out.append("    ").append(cc.destino().texto()).append(" = ").append(HEAP).append("[(int)").append(T_DIR).append("];\n");
    }

    private void emitirGuardaCampo(GuardaCampo gc, FuncionC3D f) {
        out.append("    ").append(T_DIR).append(" = ").append(expr(gc.objeto(), f)).append(" + ").append(offsetCampo(gc.objeto().tipo(), gc.campo())).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(T_DIR).append("] = ").append(expr(gc.valor(), f)).append(";\n");
    }

    private int offsetCampo(String tipo, String campo) {
        EstructuraC3D e = estructuras.get(tipo);
        if (e == null) return 0;
        int off = 0;
        for (CampoC3D c : e.campos()) {
            if (c.nombre().equals(campo)) return off;
            off += c.tipo().endsWith("[]") ? (c.tamano() > 0 ? c.tamano() + 1 : 1) : 1;
        }
        return 0;
    }

    // ---------- RESERVA DE ESTRUCTURA ----------

    private void emitirReservaEstructura(ReservaEstructura re, FuncionC3D f) {
        EstructuraC3D e = estructuras.get(re.estructura());
        int tam = 0;
        if (e != null) {
            for (CampoC3D c : e.campos()) {
                tam += c.tipo().endsWith("[]") ? (c.tamano() > 0 ? c.tamano() + 1 : 1) : 1;
            }
        }
        if (tam == 0) tam = 1;
        out.append("    // --- reserva de estructura ---\n");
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

    // ---------- NUEVO OBJETO (TODO) ----------

    private void emitirNuevoObjeto(NuevoObjeto no, FuncionC3D f) {
        out.append("    // TODO emisor C: NuevoObjeto ").append(no.clase()).append("\n");
    }

    // ---------- LLAMADAS ----------

    private void emitirLlamada(Llamada ll, FuncionC3D f) {
        FuncionC3D destino = funciones.get(ll.funcion());
        if (destino == null) {
            out.append("    // TODO llamada a funcion desconocida: ").append(ll.funcion()).append("\n");
            return;
        }
        int id = idDeLlamada.getOrDefault(ll, 0);
        String etRet = "retorno_" + ll.funcion() + "_" + id;
        int tamMarcoActual = tamanoMarco(f);

        out.append("    // --- llamada a ").append(ll.funcion()).append(" ---\n");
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
        out.append("    // --- fin llamada ---\n");
    }

    private int tamanoMarco(FuncionC3D f) {
        boolean esMain = "main".equals(f.nombre());
        int base = esMain ? 0 : 2 + f.parametros().size();
        Map<String, Integer> offsets = offsetsLocales.getOrDefault(f.nombre(), Map.of());
        int max = base;
        for (int v : offsets.values()) if (v >= max) max = v + 1;
        return max;
    }

    // ---------- IMPRIMIR / LEER ----------

    private void emitirImprimir(ImprimirConsola imp, FuncionC3D f) {
        Operando valor = imp.valor();
        String tipo = valor.tipo();
        if (TiposCanonicos.TEXTO.equals(tipo)) {
            out.append("    // --- imprimir texto (bucle inline) ---\n");
            out.append("    ").append(T_CAD).append(" = ").append(expr(valor, f)).append(";\n");
            out.append("  L_imp:\n");
            out.append("    ").append(T_CAR).append(" = ").append(HEAP).append("[(int)").append(T_CAD).append("];\n");
            out.append("    if (").append(T_CAR).append(" == -1) goto L_imp_fin;\n");
            out.append("    printf(\"%c\", (char)").append(T_CAR).append(");\n");
            out.append("    ").append(T_CAD).append(" = ").append(T_CAD).append(" + 1;\n");
            out.append("    goto L_imp;\n");
            out.append("  L_imp_fin:\n");
            out.append("    // --- fin imprimir texto ---\n");
        } else if (TiposCanonicos.DECIMAL.equals(tipo)) {
            out.append("    printf(\"%f\", ").append(expr(valor, f)).append(");\n");
        } else if (TiposCanonicos.CARACTER.equals(tipo)) {
            out.append("    printf(\"%c\", (char)").append(expr(valor, f)).append(");\n");
        } else {
            out.append("    printf(\"%d\", (int)").append(expr(valor, f)).append(");\n");
        }
        if (imp.saltoDeLinea()) out.append("    printf(\"%c\", 10);\n");
    }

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

    // ---------- SALTO CONDICIONAL / RETORNO ----------

    private void emitirSaltoCondicional(SaltoCondicional sc, FuncionC3D f) {
        out.append("    if (").append(expr(sc.izquierda(), f)).append(" ").append(sc.operador()).append(" ")
                .append(expr(sc.derecha(), f)).append(") goto L").append(sc.etiqueta()).append(";\n");
    }

    private void emitirRetorno(RetornoFuncion ret, FuncionC3D f) {
        if (ret.valor() != null) {
            out.append("    ").append(STACK).append("[(int)").append(P).append("] = ")
                    .append(expr(ret.valor(), f)).append(";\n");
        }
        out.append("    goto ").append(f.nombre()).append("_fin;\n");
    }

    // ---------- HELPERS ----------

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