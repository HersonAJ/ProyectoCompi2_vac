package com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoSentenciaP;

public record InterrupcionCicloP(int linea, int columna, String tipo) implements NodoSentenciaP {
    @Override
    public TipoNodoSentenciaP tipoNodo() { return TipoNodoSentenciaP.INTERRUPCION_CICLO; }
}
