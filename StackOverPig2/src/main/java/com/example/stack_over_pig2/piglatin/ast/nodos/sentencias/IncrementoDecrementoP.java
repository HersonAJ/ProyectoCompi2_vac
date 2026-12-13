package com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoSentencia;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoSentenciaP;

public record IncrementoDecrementoP(int linea, int columna, String operador,
                                    NodoExprComun operando, boolean prefijo) implements NodoSentenciaP {
    @Override
    public TipoNodoSentencia tipoNodo() { return TipoNodoSentencia.INCREMENTO_DECREMENTO; }
}
