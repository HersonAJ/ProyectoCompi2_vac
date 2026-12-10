package com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;

import java.util.List;

public record RamaAliterP(int linea, int columna, NodoExprP condicion,
                          List<NodoSentenciaP> cuerpo) { }