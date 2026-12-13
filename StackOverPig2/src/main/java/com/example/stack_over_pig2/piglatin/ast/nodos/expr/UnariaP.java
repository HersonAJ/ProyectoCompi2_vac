package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoExpr;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

public record UnariaP(int linea, int columna, String operador, NodoExprComun operando) implements NodoExprP {
    @Override public TipoNodoExpr tipoNodo() { return TipoNodoExpr.UNARIA; }
}