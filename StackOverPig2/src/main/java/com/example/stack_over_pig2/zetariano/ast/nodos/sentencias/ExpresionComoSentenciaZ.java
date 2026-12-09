package com.example.stack_over_pig2.zetariano.ast.nodos.sentencias;

import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoSentenciaZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoSentenciaZ;

public record ExpresionComoSentenciaZ(int linea, int columna, NodoExprZ expresion) implements NodoSentenciaZ {
    @Override
    public TipoNodoSentenciaZ tipoNodo() { return TipoNodoSentenciaZ.EXPRESION_COMO_SENTENCIA; }
}