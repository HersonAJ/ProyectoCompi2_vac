package com.example.stack_over_pig2.zetariano.ast.nodos.expr;


import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoExprZ;

public record LiteralEnteroZ(int linea, int columna, int valor) implements NodoExprZ {
    @Override
    public TipoNodoExprZ tipoNodo() { return TipoNodoExprZ.LITERAL_ENTERO; }
}