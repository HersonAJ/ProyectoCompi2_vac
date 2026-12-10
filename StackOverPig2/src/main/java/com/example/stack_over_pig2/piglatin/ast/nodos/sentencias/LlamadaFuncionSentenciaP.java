package com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.LlamadaFuncionP;

public record LlamadaFuncionSentenciaP(int linea, int columna,
                                       LlamadaFuncionP llamada) implements NodoSentenciaP {
    @Override
    public TipoNodoSentenciaP tipoNodo() { return TipoNodoSentenciaP.LLAMADA_FUNCION_SENTENCIA; }
}