package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

public record LiteralDecimalP(int linea, int columna, double valor) implements NodoExprP {
    @Override public TipoNodoExprP tipoNodo() { return TipoNodoExprP.LITERAL_DECIMAL; }
}
