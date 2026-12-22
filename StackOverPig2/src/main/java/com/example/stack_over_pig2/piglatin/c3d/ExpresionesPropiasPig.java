package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.generador.ExpresionesPropias;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradorExpresiones;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.InstanciaObjetoP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.LiteralNuloP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.UnariaP;

/** Expresiones que solo existen en Pig: el '-' unario, 'novus' y 'null'. */
public class ExpresionesPropiasPig implements ExpresionesPropias {

    @Override
    public boolean maneja(NodoExprComun expr) {
        return expr instanceof UnariaP || expr instanceof InstanciaObjetoP || expr instanceof LiteralNuloP;
    }

    @Override
    public Operando generar(NodoExprComun expr, GeneradorExpresiones base) {
        return switch (expr) {
            case UnariaP u -> base.unaria(u.operador(), u.operando());
            case InstanciaObjetoP i -> base.llamadas().nuevoObjeto(i.tipoClase(), i.argumentos());
            default -> new Literal(null, TiposCanonicos.NULO);   // LiteralNuloP
        };
    }
}