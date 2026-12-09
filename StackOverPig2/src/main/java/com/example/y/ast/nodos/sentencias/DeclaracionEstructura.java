package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.NodoSentencia;
import com.example.y.ast.nodos.TipoNodoSentencia;

import java.util.List;

public record DeclaracionEstructura(int linea, int columna, String tipoEstructura, String nombre,
                                    List<NodoExpr> inicializacion) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.DECLARACION_ESTRUCTURA;
    }
}