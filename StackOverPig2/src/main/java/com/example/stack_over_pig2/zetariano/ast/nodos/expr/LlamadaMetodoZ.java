package com.example.stack_over_pig2.zetariano.ast.nodos.expr;

import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoExprZ;

import java.util.List;

public record LlamadaMetodoZ(int linea, int columna, NodoExprZ objeto,
                             String nombre, List<NodoExprZ> argumentos) implements NodoExprZ {
    @Override
    public TipoNodoExprZ tipoNodo() { return TipoNodoExprZ.LLAMADA_METODO; }
}