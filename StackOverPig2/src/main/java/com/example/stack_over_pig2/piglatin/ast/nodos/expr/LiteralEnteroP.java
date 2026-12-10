package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

public record LiteralEnteroP(int linea, int columna, int valor) implements NodoExprP {
    @Override public TipoNodoExprP tipoNodo() { return TipoNodoExprP.LITERAL_ENTERO; }
}