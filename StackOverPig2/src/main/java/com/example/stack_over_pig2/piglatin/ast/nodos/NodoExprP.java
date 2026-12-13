package com.example.stack_over_pig2.piglatin.ast.nodos;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.*;

public sealed interface NodoExprP extends NodoExprComun permits
        ListaLiteralP,
        UnariaP,

        InstanciaObjetoP,
        LiteralNuloP {

}