package com.example.stack_over_pig2.zetariano.ast.nodos.sentencias;

import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoSentenciaZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoSentenciaZ;

public record AsignacionZ(int linea, int columna, String operador,
                          NodoExprZ destino, NodoExprZ valor) implements NodoSentenciaZ {
    @Override
    public TipoNodoSentenciaZ tipoNodo() { return TipoNodoSentenciaZ.ASIGNACION; }
}