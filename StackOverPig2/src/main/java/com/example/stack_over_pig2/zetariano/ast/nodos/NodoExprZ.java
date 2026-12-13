package com.example.stack_over_pig2.zetariano.ast.nodos;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.expr.*;


public sealed interface NodoExprZ extends NodoExprComun permits
        //Nodos comunes
        LiteralEntero,
        LiteralDecimal,
        LiteralCadena,
        LiteralCaracter,
        LiteralBool,
        Identificador,
        AccesoArray,
        AccesoAtributo,
        Binaria ,
        IncrementoDecremento,
        LlamadaFuncion,
        LlamadaMetodo,

        //nodos especificos
        LiteralNuloZ,
        ListaLiteralZ,
        UnariaZ,
        TernariaZ,
        InstanciaObjetoZ,
        ArregloNuevoZ,
        ObjetoActualZ,
        LlamadaMetodoSuperZ {
}
