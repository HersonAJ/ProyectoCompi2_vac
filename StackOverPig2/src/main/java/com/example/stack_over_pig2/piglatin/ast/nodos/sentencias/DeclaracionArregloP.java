package com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoSentenciaP;

import java.util.List;

public record DeclaracionArregloP(int linea, int columna, String tipo, String nombre,
                                  int tamano, List<NodoExprP> inicializacion) implements NodoSentenciaP {
    @Override
    public TipoNodoSentenciaP tipoNodo() { return TipoNodoSentenciaP.DECLARACION_ARREGLO; }
}