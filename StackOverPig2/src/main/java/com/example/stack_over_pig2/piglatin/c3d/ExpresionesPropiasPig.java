package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.generador.ExpresionesPropias;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradorExpresiones;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.UnariaP;

import java.util.Optional;

/** Expresiones que solo existen en Pig. (Los objetos con 'novus' se agregan en el paso de clases.) */
public class ExpresionesPropiasPig implements ExpresionesPropias {

    @Override
    public Optional<Operando> generar(NodoExprComun expr, GeneradorExpresiones base) {
        if (expr instanceof UnariaP u) return Optional.of(base.unaria(u.operador(), u.operando()));
        return Optional.empty();
    }
}