package com.example.stack_over_pig2.Y.c3d;

import com.example.stack_over_pig2.Y.ast.nodos.expr.Leer;
import com.example.stack_over_pig2.Y.ast.nodos.expr.Unaria;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.generador.ExpresionesPropias;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradorExpresiones;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

/** Expresiones que solo existen en Y: la negación/! y leer(). */
public class ExpresionesPropiasY implements ExpresionesPropias {

    @Override
    public boolean maneja(NodoExprComun expr) { return expr instanceof Unaria || expr instanceof Leer; }

    @Override
    public Operando generar(NodoExprComun expr, GeneradorExpresiones base) {
        if (expr instanceof Unaria u) return base.unaria(u.operador(), u.operando());
        throw new UnsupportedOperationException(
                "Y C3D: leer() solo se soporta como valor inicial o asignado a una variable");
    }
}