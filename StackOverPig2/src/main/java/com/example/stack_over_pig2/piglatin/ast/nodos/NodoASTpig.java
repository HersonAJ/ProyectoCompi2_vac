package com.example.stack_over_pig2.piglatin.ast.nodos;

public sealed interface NodoASTpig permits NodoExprP, NodoSentenciaP, NodoProgramaP, NodoImportacionP {
    int linea();
    int columna();
}