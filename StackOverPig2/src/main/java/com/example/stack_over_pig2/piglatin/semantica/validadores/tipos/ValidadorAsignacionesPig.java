package com.example.stack_over_pig2.piglatin.semantica.validadores.tipos;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.AccesoArray;
import com.example.stack_over_pig2.comun.expr.AccesoAtributo;
import com.example.stack_over_pig2.comun.expr.Identificador;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.AsignacionP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.SimboloVariablePig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.List;
import java.util.Optional;

/**
 * Categoria: TIPOS (destino de asignacion).
 *   - Destino no asignable
 *   - Asignar a una funcion, clase o estructura importada, o a un arreglo completo
 */
public class ValidadorAsignacionesPig {

    private final TablaSimbolosPig tabla;
    private final List<ErrorSemantico> errores;

    public ValidadorAsignacionesPig(TablaSimbolosPig tabla, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.errores = errores;
    }

    public void validarDestino(AsignacionP asignacion) {
        NodoExprComun destino = asignacion.destino();
        if (destino instanceof Identificador id) {
            validarIdentificadorComoDestino(id);
        }
        if (!esDestinoValido(destino)) {
            errores.add(new ErrorSemantico(destino.linea(), destino.columna(), "Destino invalido",
                    "El lado izquierdo de una asignacion debe ser una variable, "
                            + "un elemento de arreglo o un atributo"));
        }
    }

    private void validarIdentificadorComoDestino(Identificador id) {
        String nombre = id.nombre();

        if (tabla.buscarFuncion(nombre).isPresent()) {
            errores.add(new ErrorSemantico(id.linea(), id.columna(), "Asignacion invalida",
                    "'" + nombre + "' es una funcion y no puede ser destino de asignacion"));
            return;
        }
        if (tabla.buscarClase(nombre).isPresent()) {
            errores.add(new ErrorSemantico(id.linea(), id.columna(), "Asignacion invalida",
                    "'" + nombre + "' es una clase y no puede ser destino de asignacion"));
            return;
        }
        if (tabla.buscarEstructura(nombre).isPresent()) {
            errores.add(new ErrorSemantico(id.linea(), id.columna(), "Asignacion invalida",
                    "'" + nombre + "' es una estructura y no puede ser destino de asignacion"));
            return;
        }

        Optional<SimboloVariablePig> simbolo = tabla.buscarVariable(nombre);
        if (simbolo.isPresent() && simbolo.get().dimensiones() > 0) {
            errores.add(new ErrorSemantico(id.linea(), id.columna(), "Asignacion invalida",
                    "No se puede asignar a '" + nombre + "' porque es un arreglo. "
                            + "Use un indice: '" + nombre + "[indice] = ...'"));
        }
    }

    private boolean esDestinoValido(NodoExprComun expr) {
        return expr instanceof Identificador || expr instanceof AccesoArray || expr instanceof AccesoAtributo;
    }
}