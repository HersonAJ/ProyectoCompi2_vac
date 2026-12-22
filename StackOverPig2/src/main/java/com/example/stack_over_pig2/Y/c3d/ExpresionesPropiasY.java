package com.example.stack_over_pig2.Y.c3d;

import com.example.stack_over_pig2.Y.ast.nodos.expr.Leer;
import com.example.stack_over_pig2.Y.ast.nodos.expr.Unaria;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.generador.ExpresionesPropias;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradorExpresiones;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

import java.util.Optional;

/** Expresiones que solo existen en Y: la negación/! y leer(). */
public class ExpresionesPropiasY implements ExpresionesPropias {

    @Override
    public Optional<Operando> generar(NodoExprComun expr, GeneradorExpresiones base) {
        if (expr instanceof Unaria u) return Optional.of(base.unaria(u.operador(), u.operando()));
        if (expr instanceof Leer) {
            throw new UnsupportedOperationException(
                    "Y C3D: leer() solo se soporta como valor inicial o asignado a una variable");
        }
        return Optional.empty();
    }
}