package com.example.stack_over_pig2.Y.ast.nodos.expr;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoExpr;

public record Unaria(int linea, int columna, String operador, NodoExprComun operando, boolean prefijo) implements NodoExpr {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.UNARIA; }
}