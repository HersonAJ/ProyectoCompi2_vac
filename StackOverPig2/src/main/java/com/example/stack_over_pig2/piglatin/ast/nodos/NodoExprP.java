package com.example.stack_over_pig2.piglatin.ast.nodos;

import com.example.stack_over_pig2.piglatin.ast.nodos.expr.*;

public sealed interface NodoExprP extends NodoASTpig permits
        LiteralEnteroP,
        LiteralDecimalP,
        LiteralTextoP,
        LiteralCaracterP,
        LiteralBoolP,
        ListaLiteralP,
        IdentificadorP,
        AccesoArrayP,
        AccesoAtributoP,
        BinariaP,
        IncrementoDecrementoP,
        UnariaP,
        LlamadaFuncionP,
        LlamadaMetodoP,

        InstanciaObjetoP,
        LiteralNuloP {

    TipoNodoExprP tipoNodo();

}