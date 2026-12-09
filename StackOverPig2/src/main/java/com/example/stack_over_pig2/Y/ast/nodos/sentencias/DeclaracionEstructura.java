package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.Y.ast.nodos.TipoNodoSentencia;

import java.util.List;

public record DeclaracionEstructura(int linea, int columna, String tipoEstructura, String nombre,
                                    List<NodoExpr> inicializacion) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.DECLARACION_ESTRUCTURA;
    }
}