package com.example.stack_over_pig2.zetariano.ast.nodos;

public sealed interface NodoASTz permits NodoExprZ, NodoSentenciaZ,
        NodoPrograma, NodoClase, NodoAtributoZ, NodoParametroZ, NodoConstructor, NodoMetodo {

    int linea();
    int columna();
}
