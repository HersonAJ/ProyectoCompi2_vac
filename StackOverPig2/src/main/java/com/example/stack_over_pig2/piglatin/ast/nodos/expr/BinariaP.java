package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

public record BinariaP(int linea, int columna, String operador,
                       NodoExprP izquierda, NodoExprP derecha) implements NodoExprP {
    @Override public TipoNodoExprP tipoNodo() { return TipoNodoExprP.BINARIA; }
}
