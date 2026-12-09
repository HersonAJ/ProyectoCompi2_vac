package com.example.stack_over_pig2.zetariano.ast.nodos.sentencias;

import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoSentenciaZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoSentenciaZ;

public record DeclaracionVariableZ(int linea, int columna, String tipo, String nombre,
                                   int dimensiones, NodoExprZ inicializacion) implements NodoSentenciaZ {
    @Override
    public TipoNodoSentenciaZ tipoNodo() { return TipoNodoSentenciaZ.DECLARACION_VARIABLE; }
}