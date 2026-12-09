package com.example.y.ast.nodos.expr;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.TipoNodoExpr;

public record LiteralCadena(int linea, int columna, String valor) implements NodoExpr {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.LITERAL_CADENA; }
}