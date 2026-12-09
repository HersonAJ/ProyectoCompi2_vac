package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.NodoSentencia;
import com.example.y.ast.nodos.TipoNodoSentencia;

public record DeclaracionVariable(int linea, int columna, String tipo, String nombre,
                                  NodoExpr inicializacion) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.DECLARACION_VARIABLE;
    }
}
