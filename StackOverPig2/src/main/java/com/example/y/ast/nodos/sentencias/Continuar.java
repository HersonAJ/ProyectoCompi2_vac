package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoSentencia;
import com.example.y.ast.nodos.TipoNodoSentencia;

public record Continuar(int linea, int columna) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.CONTINUAR;
    }
}