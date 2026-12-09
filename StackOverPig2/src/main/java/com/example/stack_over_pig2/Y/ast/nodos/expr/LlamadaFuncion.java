package com.example.stack_over_pig2.Y.ast.nodos.expr;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.TipoNodoExpr;

import java.util.List;

public record LlamadaFuncion(int linea, int columna, String nombre, List<NodoExpr> argumentos) implements NodoExpr {
    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.LLAMADA_FUNCION; }
}