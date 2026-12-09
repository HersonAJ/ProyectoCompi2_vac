package com.example.y.ast.nodos;

import com.example.y.ast.nodos.expr.*;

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