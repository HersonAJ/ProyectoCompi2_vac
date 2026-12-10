package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

public record IncrementoDecrementoP(int linea, int columna, String operador,
                                    NodoExprP operando, boolean prefijo) implements NodoExprP {
    @Override public TipoNodoExprP tipoNodo() { return TipoNodoExprP.INCREMENTO_DECREMENTO; }
}