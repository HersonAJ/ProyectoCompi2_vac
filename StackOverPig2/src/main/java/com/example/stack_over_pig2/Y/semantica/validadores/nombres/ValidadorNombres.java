package com.example.stack_over_pig2.Y.semantica.validadores.nombres;

import com.example.stack_over_pig2.Y.ast.nodos.expr.Unaria;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.TablaSimbolosY;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.*;

import java.util.List;

/**
 * Categoria: NOMBRES.
 *   - Identificador no declarado  -> resolverNombre
 *   - Funcion no declarada        -> resolverLlamadaFuncion
 *   - Estructura no declarada     -> resolverTipoEstructura
 */
public class ValidadorNombres {

    private final TablaSimbolosY tabla;
    private final List<ErrorSemantico> errores;

    public ValidadorNombres(TablaSimbolosY tabla, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.errores = errores;
    }

    /** Recorre una expresion y reporta identificadores y funciones que no existen. */
    public void resolverExpresion(NodoExprComun expr) {
        if (expr == null) return;

        if (expr instanceof Identificador id) {
            resolverNombre(id.nombre(), id.linea(), id.columna());
        } else if (expr instanceof AccesoArray acceso) {
            resolverExpresion(acceso.arreglo());
            resolverExpresion(acceso.indice());
        } else if (expr instanceof AccesoAtributo acceso) {
            resolverExpresion(acceso.objeto());
        } else if (expr instanceof Binaria bin) {
            resolverExpresion(bin.izquierda());
            resolverExpresion(bin.derecha());
        } else if (expr instanceof Unaria un) {
            resolverExpresion(un.operando());
        } else if (expr instanceof IncrementoDecremento inc) {
            resolverExpresion(inc.operando());
        } else if (expr instanceof LlamadaFuncion llamada) {
            resolverLlamadaFuncion(llamada.nombre(), llamada.linea(), llamada.columna());
            for (NodoExprComun arg : llamada.argumentos()) resolverExpresion(arg);
        }
    }

    /** Si no existe como variable ni como funcion, reporta error. */
    public void resolverNombre(String nombre, int linea, int columna) {
        if (tabla.buscarVariableY(nombre).isEmpty() && tabla.buscarFuncion(nombre).isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna,
                    "Identificador no declarado",
                    "'" + nombre + "' no existe en el ambito actual"));
        }
    }

    public void resolverLlamadaFuncion(String nombre, int linea, int columna) {
        if (tabla.buscarFuncion(nombre).isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna,
                    "Funcion no declarada",
                    "La funcion '" + nombre + "' no existe"));
        }
    }

    public void resolverTipoEstructura(String nombreTipo, int linea, int columna) {
        if (nombreTipo != null && tabla.buscarEstructura(nombreTipo).isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna,
                    "Estructura no declarada",
                    "El tipo '" + nombreTipo + "' no corresponde a ninguna estructura declarada"));
        }
    }
}