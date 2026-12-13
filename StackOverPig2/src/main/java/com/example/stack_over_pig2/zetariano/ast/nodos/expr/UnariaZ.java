package com.example.stack_over_pig2.zetariano.ast.nodos.expr;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoExpr;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoExprZ;

public record UnariaZ(int linea, int columna, String operador, NodoExprComun operando) implements NodoExprZ {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.UNARIA; }
}