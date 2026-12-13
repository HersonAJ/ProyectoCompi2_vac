package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.comun.TipoNodoExpr;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

public record LiteralNuloP(int linea, int columna) implements NodoExprP {
    @Override public TipoNodoExpr tipoNodo() { return TipoNodoExpr.LITERAL_NULO; }
}
