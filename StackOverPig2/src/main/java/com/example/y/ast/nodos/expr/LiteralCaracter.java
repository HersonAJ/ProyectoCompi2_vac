package com.example.y.ast.nodos.expr;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.TipoNodoExpr;

public record LiteralCaracter(int linea, int columna, char valor) implements NodoExpr {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.LITERAL_CARACTER; }
}