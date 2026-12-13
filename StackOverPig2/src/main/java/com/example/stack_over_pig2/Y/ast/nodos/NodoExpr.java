package com.example.stack_over_pig2.Y.ast.nodos;

import com.example.stack_over_pig2.comun.NodoExprComun;

public sealed interface NodoExpr extends NodoExprComun permits
        // nodos en común
        com.example.stack_over_pig2.comun.expr.LiteralEntero,
        com.example.stack_over_pig2.comun.expr.LiteralDecimal,
        com.example.stack_over_pig2.comun.expr.LiteralCadena,
        com.example.stack_over_pig2.comun.expr.LiteralCaracter,
        com.example.stack_over_pig2.comun.expr.LiteralBool,
        com.example.stack_over_pig2.comun.expr.Identificador,
        com.example.stack_over_pig2.comun.expr.AccesoArray,
        com.example.stack_over_pig2.comun.expr.AccesoAtributo,
        com.example.stack_over_pig2.comun.expr.Binaria,
        com.example.stack_over_pig2.comun.expr.IncrementoDecremento,
        com.example.stack_over_pig2.comun.expr.LlamadaFuncion,
        com.example.stack_over_pig2.comun.expr.LlamadaMetodo,
        // nodos específicos de .y
        com.example.stack_over_pig2.Y.ast.nodos.expr.Unaria,
        com.example.stack_over_pig2.Y.ast.nodos.expr.Leer {
}