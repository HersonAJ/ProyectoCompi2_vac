package com.example.y.ast.nodos;

//nodo raiz para el AST del lenguaje Y?
public sealed interface NodoASTy permits NodoExpr,
        NodoSentencia, NodoEstructura, NodoFuncion,
        NodoProgramaY, NodoAtributo, NodoParametro  {

    int linea();
    int columna();
}
