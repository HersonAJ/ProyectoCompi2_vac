package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoEstructura;
import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.Y.ast.nodos.TipoNodoSentencia;

public record DeclaracionEstructuraLocal(int linea, int columna,
                                         NodoEstructura.Estructura estructura) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.DECLARACION_ESTRUCTURA_LOCAL;
    }
}