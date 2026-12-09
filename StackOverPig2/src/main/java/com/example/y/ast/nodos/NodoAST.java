package com.example.y.ast.nodos;

//nodo raiz para el AST del lenguaje Y?
public sealed interface NodoAST permits NodoExpr  {

    int linea();
    int columna();
}
