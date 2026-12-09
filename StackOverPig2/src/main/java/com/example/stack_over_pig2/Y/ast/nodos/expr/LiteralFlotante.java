package com.example.stack_over_pig2.Y.ast.nodos.expr;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.TipoNodoExpr;

public record LiteralFlotante(int linea, int columna, double valor) implements NodoExpr {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.LITERAL_FLOTANTE; }
}