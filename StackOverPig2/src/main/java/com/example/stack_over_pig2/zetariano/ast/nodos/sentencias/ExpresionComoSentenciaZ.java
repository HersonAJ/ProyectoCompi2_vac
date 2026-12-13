package com.example.stack_over_pig2.zetariano.ast.nodos.sentencias;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoSentencia;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoSentenciaZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoSentenciaZ;

public record ExpresionComoSentenciaZ(int linea, int columna, NodoExprComun expresion) implements NodoSentenciaZ {
    @Override
    public TipoNodoSentencia tipoNodo() { return TipoNodoSentencia.EXPRESION_COMO_SENTENCIA; }
}