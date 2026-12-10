package com.example.stack_over_pig2.piglatin.ast.nodos;

public sealed interface NodoASTpig permits NodoExprP, NodoSentencia, NodoPrograma, NodoImportacion {
    int linea();
    int columna();
}