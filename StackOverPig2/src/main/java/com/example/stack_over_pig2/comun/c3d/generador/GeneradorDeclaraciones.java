package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoArreglo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.ReservaEstructura;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.CampoC3D;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.ListaLiteralP;

import java.util.ArrayList;
import java.util.List;

public class GeneradorDeclaraciones {

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresiones expresiones;
    private final ResolvedorCampos campos;

    public GeneradorDeclaraciones(CuerpoFuncion cuerpo, GeneradorExpresiones expresiones, ResolvedorCampos campos) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
        this.campos = campos;
    }

    public void variable(String tipo, String nombre, NodoExprComun inicializacion) {
        Operando valor = inicializacion == null ? null : expresiones.generar(inicializacion);
        String t = tipo != null ? TiposCanonicos.canonico(tipo) : valor.tipo();
        Variable v = cuerpo.nombres().declarar(nombre, t);
        cuerpo.emitir(new AsignacionVariable(v, valor == null ? valorPorDefecto(t) : ConversorTipos.a(cuerpo, valor, t)));
    }

    public void arreglo(String tipo, String nombre, int tamano, List<NodoExprComun> inicializacion) {
        String elemento = TiposCanonicos.canonico(tipo);
        List<Operando> valores = evaluar(inicializacion);
        Variable v = cuerpo.nombres().declarar(nombre, elemento + "[]");
        cuerpo.emitir(new NuevoArreglo(v, elemento, new Literal(tamano, TiposCanonicos.ENTERO)));
        for (int i = 0; i < valores.size(); i++) {
            cuerpo.emitir(new GuardaElemento(v, new Literal(i, TiposCanonicos.ENTERO),
                    ConversorTipos.a(cuerpo, valores.get(i), elemento)));
        }
    }

    public void matriz(String tipo, String nombre, int filas, int columnas, List<List<NodoExprComun>> inicializacion) {
        String elemento = TiposCanonicos.canonico(tipo);
        List<List<Operando>> valores = new ArrayList<>();
        if (inicializacion != null) for (List<NodoExprComun> fila : inicializacion) valores.add(evaluar(fila));

        Operando reservada = ReservaArreglos.reservar(cuerpo, elemento, List.<Operando>of(
                new Literal(filas, TiposCanonicos.ENTERO), new Literal(columnas, TiposCanonicos.ENTERO)));
        Variable m = cuerpo.nombres().declarar(nombre, elemento + "[][]");
        cuerpo.emitir(new AsignacionVariable(m, reservada));

        for (int i = 0; i < valores.size(); i++) {
            Temporal filaI = cuerpo.nuevoTemporal(elemento + "[]");
            cuerpo.emitir(new CargaElemento(filaI, m, new Literal(i, TiposCanonicos.ENTERO)));
            for (int j = 0; j < valores.get(i).size(); j++) {
                cuerpo.emitir(new GuardaElemento(filaI, new Literal(j, TiposCanonicos.ENTERO),
                        ConversorTipos.a(cuerpo, valores.get(i).get(j), elemento)));
            }
        }
    }

    public void estructura(String tipoEstructura, String nombre, List<NodoExprComun> inicializacion) {
        EstructuraC3D def = definicion(tipoEstructura);
        List<? extends NodoExprComun> valores = inicializacion == null ? List.of() : inicializacion;
        if (def.campos().size() > 1 && valores.size() == 1 && valores.get(0) instanceof ListaLiteralP l) {
            valores = l.elementos();
        }
        Variable v = cuerpo.nombres().declarar(nombre, tipoEstructura);
        cuerpo.emitir(new ReservaEstructura(v, tipoEstructura));
        llenar(v, def, valores);
    }


    private EstructuraC3D definicion(String tipo) {
        return campos.estructura(tipo).orElseThrow(() ->
                new IllegalStateException("C3D: estructura no encontrada: " + tipo));
    }

    // Guarda cada valor en su campo; una lista anidada llena la estructura o el arreglo de ese campo.
    private void llenar(Operando destino, EstructuraC3D def, List<? extends NodoExprComun> valores) {
        for (int i = 0; i < valores.size() && i < def.campos().size(); i++) {
            CampoC3D campo = def.campos().get(i);
            NodoExprComun valor = valores.get(i);
            if (campo.tipo().endsWith("[]")) {
                String elemento = campo.tipo().substring(0, campo.tipo().length() - 2);
                Temporal dentro = cuerpo.nuevoTemporal(campo.tipo());
                cuerpo.emitir(new CargaCampo(dentro, destino, campo.nombre()));
                if (valor instanceof ListaLiteralP lista) {
                    int j = 0;
                    for (NodoExprComun e : lista.elementos()) {
                        cuerpo.emitir(new GuardaElemento(dentro, new Literal(j++, TiposCanonicos.ENTERO),
                                ConversorTipos.a(cuerpo, expresiones.generar(e), elemento)));
                    }
                } else {
                    CopiadorArreglos.copiar(cuerpo, dentro, expresiones.generar(valor), campo.tamano(), elemento);
                }
            } else if (valor instanceof ListaLiteralP lista) {
                Temporal interna = cuerpo.nuevoTemporal(campo.tipo());
                cuerpo.emitir(new ReservaEstructura(interna, campo.tipo()));
                llenar(interna, definicion(campo.tipo()), lista.elementos());
                cuerpo.emitir(new GuardaCampo(destino, campo.nombre(), interna));
            } else {
                cuerpo.emitir(new GuardaCampo(destino, campo.nombre(),
                        ConversorTipos.a(cuerpo, expresiones.generar(valor), campo.tipo())));
            }
        }
    }

    private List<Operando> evaluar(List<NodoExprComun> expresionesFuente) {
        List<Operando> valores = new ArrayList<>();
        if (expresionesFuente != null) {
            for (NodoExprComun e : expresionesFuente) {
                if (e instanceof ListaLiteralP l) {
                    for (NodoExprComun elem : l.elementos()) valores.add(expresiones.generar(elem));
                } else {
                    valores.add(expresiones.generar(e));
                }
            }
        }
        return valores;
    }

    private Operando valorPorDefecto(String tipo) {
        return switch (tipo) {
            case TiposCanonicos.ENTERO -> new Literal(0, tipo);
            case TiposCanonicos.DECIMAL -> new Literal(0.0, tipo);
            case TiposCanonicos.CARACTER -> new Literal("\\0", tipo);
            case TiposCanonicos.BOOLEANO -> new Literal(false, tipo);
            case TiposCanonicos.TEXTO -> new Literal("", tipo);
            default -> new Literal(null, TiposCanonicos.NULO);
        };
    }

}