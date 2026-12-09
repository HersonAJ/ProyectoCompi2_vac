package com.example.stack_over_pig2.zetariano.ast.nodos;

import com.example.stack_over_pig2.zetariano.ast.nodos.expr.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.expr.LiteralEnteroZ;

public sealed interface NodoExprZ extends NodoASTz permits
        LiteralEnteroZ,
        LiteralDecimalZ,
        LiteralCadenaZ,
        LiteralCaracterZ,
        LiteralBoolZ,
        LiteralNuloZ,
        ListaLiteralZ,
        IdentificadorZ,
        AccesoArrayZ,
        AccesoAtributoZ,
        BinariaZ,
        UnariaZ,
        IncrementoDecrementoZ,
        TernariaZ,
        LlamadaFuncionZ,
        LlamadaMetodoZ,
        InstanciaObjetoZ,
        ArregloNuevoZ,
        ObjetoActualZ,
        LlamadaMetodoSuperZ {

    TipoNodoExprZ tipoNodo();
}
