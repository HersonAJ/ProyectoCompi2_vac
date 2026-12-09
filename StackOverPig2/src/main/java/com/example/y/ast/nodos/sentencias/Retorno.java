package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.NodoSentencia;
import com.example.y.ast.nodos.TipoNodoSentencia;

public record Retorno(int linea, int columna, NodoExpr valor) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.RETORNO;
    }
}