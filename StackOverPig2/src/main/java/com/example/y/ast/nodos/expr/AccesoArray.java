package com.example.y.ast.nodos.expr;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.TipoNodoExpr;

public record AccesoArray(int linea, int columna, NodoExpr arreglo, NodoExpr indice) implements NodoExpr {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.ACCESO_ARRAY; }
}