package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.Y.ast.nodos.TipoNodoSentencia;

public record DeclaracionVariable(int linea, int columna, String tipo, String nombre,
                                  NodoExpr inicializacion) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.DECLARACION_VARIABLE;
    }
}
