package com.example.stack_over_pig2.Y.semantica;

import com.example.stack_over_pig2.Y.ast.nodos.expr.*;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.TablaSimbolosY;

import java.util.List;

public class ValidadorAlcance {

    private final TablaSimbolosY tabla;
    private final List<ErrorSemantico> errores;

    public ValidadorAlcance(TablaSimbolosY tabla, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.errores = errores;
    }


    public void resolverNombre(String nombre, int linea, int columna) {
        if (tabla.buscarVariableY(nombre).isEmpty() && tabla.buscarFuncion(nombre).isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna,
                    "Identificador no declarado",
                    "'" + nombre + "' no existe en el ámbito actual"));
        }
    }

    public void resolverLlamadaFuncion(String nombre, int linea, int columna) {
        if (tabla.buscarFuncion(nombre).isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna,
                    "Función no declarada",
                    "La función '" + nombre + "' no existe"));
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