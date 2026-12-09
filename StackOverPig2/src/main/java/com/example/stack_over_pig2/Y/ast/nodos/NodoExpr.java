package com.example.stack_over_pig2.Y.ast.nodos;


import com.example.stack_over_pig2.Y.ast.nodos.expr.*;

public sealed interface NodoExpr extends NodoASTy permits
        LiteralEntero,
        LiteralFlotante,
        LiteralCadena,
        LiteralCaracter,
        LiteralBool,
        Identificador,
        AccesoArray,
        AccesoAtributo,
        Binaria,
        Unaria,
        LlamadaFuncion,
        Leer {

    TipoNodoExpr tipoNodo();
}