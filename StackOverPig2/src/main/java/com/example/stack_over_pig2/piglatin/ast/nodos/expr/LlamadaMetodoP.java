package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

import java.util.List;

public record LlamadaMetodoP(int linea, int columna, NodoExprP objeto,
                             String nombre, List<NodoExprP> argumentos) implements NodoExprP {
    @Override public TipoNodoExprP tipoNodo() { return TipoNodoExprP.LLAMADA_METODO; }
}
