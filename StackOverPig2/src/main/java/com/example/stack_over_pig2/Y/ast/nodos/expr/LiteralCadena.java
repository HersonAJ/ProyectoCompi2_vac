package com.example.stack_over_pig2.Y.ast.nodos.expr;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.TipoNodoExpr;

public record LiteralCadena(int linea, int columna, String valor) implements NodoExpr {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.LITERAL_CADENA; }
}