package com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoSentenciaP;

import java.util.List;

public record CicloPerP(int linea, int columna, NodoSentenciaP inicializacion,
                        NodoExprP condicion, NodoSentenciaP actualizacion,
                        List<NodoSentenciaP> cuerpo) implements NodoSentenciaP {
    @Override
    public TipoNodoSentenciaP tipoNodo() { return TipoNodoSentenciaP.CICLO_PER; }
}
