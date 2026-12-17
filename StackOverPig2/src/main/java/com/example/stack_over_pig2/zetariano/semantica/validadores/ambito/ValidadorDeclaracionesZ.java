package com.example.stack_over_pig2.zetariano.semantica.validadores.ambito;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.LiteralEntero;
import com.example.stack_over_pig2.zetariano.ast.nodos.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.expr.ArregloNuevoZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.expr.ListaLiteralZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.DeclaracionVariableZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.Parametro;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.TablaSimbolosZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_tipos.TablaTiposZ;

import java.util.ArrayList;
import java.util.List;

/** Declara simbolos y tipos para .z. Antes de cada declaracion fija linea/columna. */
public class ValidadorDeclaracionesZ {

    private final TablaSimbolosZ tabla;
    private final TablaTiposZ tipos;
    private final List<ErrorSemantico> errores;

    public ValidadorDeclaracionesZ(TablaSimbolosZ tabla, TablaTiposZ tipos, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.tipos = tipos;
        this.errores = errores;
    }

    /** Declara la clase en simbolos y en tipos (debe ir antes que los atributos). */
    public void declararClase(NodoClaseZ clase) {
        tabla.posicion(clase.linea(), clase.columna());
        tabla.declararClase(clase.nombre(), clase.superClase(), clase.visibilidad());
        tipos.declararClase(clase.nombre(), clase.superClase());
    }

    public void declararAtributos(NodoClaseZ clase) {
        for (NodoAtributoZ a : clase.atributos()) {
            tabla.posicion(a.linea(), a.columna());
            if (!tabla.declararAtributo(a.nombre(), a.tipo(), a.dimensiones(), a.visibilidad())) {
                errores.add(new ErrorSemantico(a.linea(), a.columna(), "Declaracion duplicada",
                        "El atributo '" + a.nombre() + "' ya fue declarado en la clase"));
            }
            registrarArreglo(a.tipo(), a.dimensiones());
        }
    }

    public void declararConstructores(NodoClaseZ clase) {
        for (NodoConstructor c : clase.constructores()) {
            if (!c.nombre().equals(clase.nombre())) {
                errores.add(new ErrorSemantico(c.linea(), c.columna(), "Constructor invalido",
                        "'" + c.nombre() + "' no coincide con el nombre de la clase '" + clase.nombre() + "'"));
                continue;
            }
            List<Parametro> parametros = construirParametros(c.parametros(), c.nombre());
            tabla.posicion(c.linea(), c.columna());
            if (!tabla.declararConstructor(c.nombre(), parametros, c.visibilidad())) {
                errores.add(new ErrorSemantico(c.linea(), c.columna(), "Declaracion duplicada",
                        "Ya existe un constructor de '" + c.nombre() + "' con esa misma firma"));
            }
        }
    }

    public void declararMetodos(NodoClaseZ clase) {
        for (NodoMetodo m : clase.metodos()) {
            List<Parametro> parametros = construirParametros(m.parametros(), m.nombre());
            tabla.posicion(m.linea(), m.columna());
            if (!tabla.declararMetodo(m.nombre(), parametros, m.tipoRetorno(), m.visibilidad(), m.esOverride())) {
                errores.add(new ErrorSemantico(m.linea(), m.columna(), "Declaracion duplicada",
                        "Ya existe un metodo '" + m.nombre() + "' con esa misma firma"));
            }
        }
    }

    private List<Parametro> construirParametros(List<NodoParametroZ> nodos, String nombreDueño) {
        List<Parametro> parametros = new ArrayList<>();
        for (NodoParametroZ p : nodos) {
            boolean yaExiste = parametros.stream().anyMatch(x -> x.nombre().equals(p.nombre()));
            if (yaExiste) {
                errores.add(new ErrorSemantico(p.linea(), p.columna(), "Declaracion duplicada",
                        "El parametro '" + p.nombre() + "' ya fue declarado en '" + nombreDueño + "'"));
                continue;
            }
            parametros.add(new Parametro(p.nombre(), p.tipo(), 0));
        }
        return parametros;
    }

    /** Registra los parametros como variables en el scope actual. */
    public void declararParametrosEnScope(List<NodoParametroZ> parametros) {
        for (NodoParametroZ p : parametros) {
            tabla.posicion(p.linea(), p.columna());
            tabla.declararVariable(p.nombre(), p.tipo());
        }
    }

    /** Declara una variable local calculando su tamaño si es arreglo. */
    public void declararVariable(DeclaracionVariableZ d) {
        Integer tamanoConocido = calcularTamanoConocido(d.inicializacion());
        tabla.posicion(d.linea(), d.columna());
        if (!tabla.declararVariable(d.nombre(), d.tipo(), d.dimensiones(), tamanoConocido)) {
            errores.add(new ErrorSemantico(d.linea(), d.columna(), "Declaracion duplicada",
                    "'" + d.nombre() + "' ya fue declarado en este ambito"));
        }
        registrarArreglo(d.tipo(), d.dimensiones());
    }

    /** Si el tipo es arreglo, lo agrega a la tabla de tipos; si el tipo base no existe, no hace nada. */
    private void registrarArreglo(String tipoBase, int dimensiones) {
        if (dimensiones > 0) tipos.obtenerOCrearArreglo(tipoBase, dimensiones);
    }

    private Integer calcularTamanoConocido(NodoExprComun inicializacion) {
        if (inicializacion == null) return null;

        if (inicializacion instanceof ListaLiteralZ lista) {
            return lista.elementos().size();          // '{10, 20, 30}' -> 3
        }
        if (inicializacion instanceof ArregloNuevoZ arreglo && !arreglo.dimensiones().isEmpty()) {
            NodoExprComun primera = arreglo.dimensiones().get(0);
            if (primera instanceof LiteralEntero lit) {
                return lit.valor();                   // 'new int[5]' -> 5
            }
        }
        return null;
    }
}