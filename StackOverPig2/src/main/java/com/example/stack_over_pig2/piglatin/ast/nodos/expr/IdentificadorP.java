package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

public record IdentificadorP(int linea, int columna, String nombre) implements NodoExprP {
    @Override public TipoNodoExprP tipoNodo() { return TipoNodoExprP.IDENTIFICADOR; }
}