package com.example.stack_over_pig2.zetariano.ast.nodos.expr;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoExpr;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoExprZ;

import java.util.List;

public record ListaLiteralZ(int linea, int columna, List<NodoExprComun> elementos) implements NodoExprZ {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.LISTA_LITERAL; }
}
