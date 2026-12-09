package com.example.stack_over_pig2.Y.ast.nodos.expr;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.TipoNodoExpr;

public record AccesoAtributo(int linea, int columna, NodoExpr objeto, String atributo) implements NodoExpr {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.ACCESO_ATRIBUTO; }
}