package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoExpr;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

import java.util.List;

public record ListaLiteralP(int linea, int columna, List<NodoExprComun> elementos) implements NodoExprP {
    @Override public TipoNodoExpr tipoNodo() { return TipoNodoExpr.LISTA_LITERAL; }
}