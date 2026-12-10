package com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoSentenciaP;

import java.util.List;

public record CondicionalP(int linea, int columna, NodoExprP condicion,
                           List<NodoSentenciaP> cuerpoSi,
                           List<RamaAliterP> ramasAliter,
                           List<NodoSentenciaP> cuerpoAliter) implements NodoSentenciaP {
    @Override
    public TipoNodoSentenciaP tipoNodo() { return TipoNodoSentenciaP.CONDICIONAL; }
}