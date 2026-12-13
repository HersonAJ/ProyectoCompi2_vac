package com.example.stack_over_pig2.comun.expr;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoExpr;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;


public record IncrementoDecremento(int linea, int columna, String operador,
                                   NodoExprComun operando, boolean prefijo)
        implements NodoExpr, NodoExprZ, NodoExprComun {

    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.INCREMENTO_DECREMENTO; }
}