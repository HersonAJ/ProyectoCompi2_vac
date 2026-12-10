package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

public record AccesoArrayP(int linea, int columna, NodoExprP arreglo, NodoExprP indice) implements NodoExprP {
    @Override public TipoNodoExprP tipoNodo() { return TipoNodoExprP.ACCESO_ARRAY; }
}