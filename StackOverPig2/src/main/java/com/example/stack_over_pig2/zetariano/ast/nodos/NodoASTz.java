package com.example.stack_over_pig2.zetariano.ast.nodos;

public sealed interface NodoASTz permits NodoExprZ, NodoSentenciaZ,
        NodoProgramaZ, NodoClaseZ, NodoAtributoZ, NodoParametroZ, NodoConstructor, NodoMetodo, NodoImportacionZ {

    int linea();
    int columna();
}
