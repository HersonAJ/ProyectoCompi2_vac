package com.example.stack_over_pig2.zetariano.ast.nodos.expr;

import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoExprZ;

public record LiteralCadenaZ(int linea, int columna, String valor) implements NodoExprZ {
    @Override
    public TipoNodoExprZ tipoNodo() { return TipoNodoExprZ.LITERAL_CADENA; }
}
