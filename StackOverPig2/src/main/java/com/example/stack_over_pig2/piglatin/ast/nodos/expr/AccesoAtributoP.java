package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

public record AccesoAtributoP(int linea, int columna, NodoExprP objeto, String atributo) implements NodoExprP {
    @Override public TipoNodoExprP tipoNodo() { return TipoNodoExprP.ACCESO_ATRIBUTO; }
}
