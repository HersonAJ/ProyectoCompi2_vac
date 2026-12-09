package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoEstructura;
import com.example.y.ast.nodos.NodoSentencia;
import com.example.y.ast.nodos.TipoNodoSentencia;

public record DeclaracionEstructuraLocal(int linea, int columna,
                                         NodoEstructura.Estructura estructura) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.DECLARACION_ESTRUCTURA_LOCAL;
    }
}