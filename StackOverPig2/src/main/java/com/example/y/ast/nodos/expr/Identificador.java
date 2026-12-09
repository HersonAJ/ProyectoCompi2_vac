package com.example.y.ast.nodos.expr;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.TipoNodoExpr;

public record Identificador(int linea, int columna, String nombre) implements NodoExpr {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.IDENTIFICADOR; }
}
