package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.NodoSentencia;
import com.example.y.ast.nodos.TipoNodoSentencia;

import java.util.List;

public record DeclaracionArreglo(int linea, int columna, String tipo, String nombre,
                                 int tamano, List<NodoExpr> inicializacion) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.DECLARACION_ARREGLO;
    }
}