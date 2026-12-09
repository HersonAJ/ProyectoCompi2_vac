package com.example.stack_over_pig2.Y.ast.nodos;

//nodo raiz para el AST del lenguaje Y?
public sealed interface NodoASTy permits NodoExpr,
        NodoSentencia, NodoEstructura, NodoFuncion,
        NodoProgramaY, NodoAtributo, NodoParametro  {

    int linea();
    int columna();
}
