package com.example.stack_over_pig2.zetariano.ast.nodos.sentencias;

import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoSentenciaZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoSentenciaZ;

import java.util.List;

public record CondicionalZ(int linea, int columna, NodoExprZ condicion,
                           List<NodoSentenciaZ> cuerpoSi,
                           List<NodoSentenciaZ> cuerpoSino) implements NodoSentenciaZ {
    @Override
    public TipoNodoSentenciaZ tipoNodo() { return TipoNodoSentenciaZ.CONDICIONAL; }
}