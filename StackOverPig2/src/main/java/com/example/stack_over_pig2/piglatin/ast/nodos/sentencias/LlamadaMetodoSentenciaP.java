package com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.LlamadaMetodoP;

public record LlamadaMetodoSentenciaP(int linea, int columna,
                                      LlamadaMetodoP llamada) implements NodoSentenciaP {
    @Override
    public TipoNodoSentenciaP tipoNodo() { return TipoNodoSentenciaP.LLAMADA_METODO_SENTENCIA; }
}