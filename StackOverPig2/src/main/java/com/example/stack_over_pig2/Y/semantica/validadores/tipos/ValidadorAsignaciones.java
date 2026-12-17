package com.example.stack_over_pig2.Y.semantica.validadores.tipos;

import com.example.stack_over_pig2.Y.ast.nodos.sentencias.Asignacion;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.SimboloVariableY;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.TablaSimbolosY;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.Identificador;

import java.util.List;
import java.util.Optional;

/**
 * Categoria: TIPOS (destino de asignacion).
 *   - No asignar a una funcion        -> validarIdentificadorComoDestino
 *   - No asignar a un arreglo entero  -> validarIdentificadorComoDestino
 */
public class ValidadorAsignaciones {

    private final TablaSimbolosY tabla;
    private final List<ErrorSemantico> errores;

    public ValidadorAsignaciones(TablaSimbolosY tabla, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.errores = errores;
    }

    public void validarDestino(Asignacion asignacion) {
        validarDestino(asignacion.destino());
    }

    public void validarDestino(NodoExprComun destino) {
        if (destino instanceof Identificador id) validarIdentificadorComoDestino(id);
    }

    private void validarIdentificadorComoDestino(Identificador id) {
        String nombre = id.nombre();

        if (tabla.buscarFuncion(nombre).isPresent()) {
            errores.add(new ErrorSemantico(id.linea(), id.columna(), "Asignacion invalida",
                    "'" + nombre + "' es una funcion y no puede ser destino de asignacion"));
            return;
        }

        Optional<SimboloVariableY> simbolo = tabla.buscarVariableY(nombre);
        if (simbolo.isPresent() && simbolo.get().esArreglo()) {
            errores.add(new ErrorSemantico(id.linea(), id.columna(), "Asignacion invalida",
                    "No se puede asignar a '" + nombre + "' porque es un arreglo. "
                            + "Use un indice: '" + nombre + "[indice] = ...'"));
        }
    }
}