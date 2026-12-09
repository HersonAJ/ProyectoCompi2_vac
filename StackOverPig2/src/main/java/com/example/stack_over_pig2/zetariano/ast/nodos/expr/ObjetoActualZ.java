package com.example.stack_over_pig2.zetariano.ast.nodos.expr;

import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoExprZ;

public record ObjetoActualZ(int linea, int columna) implements NodoExprZ {
    @Override
    public TipoNodoExprZ tipoNodo() { return TipoNodoExprZ.OBJETO_ACTUAL; }
}