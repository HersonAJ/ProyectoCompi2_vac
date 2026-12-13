package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoSentencia;

import java.util.List;

public record DeclaracionMatriz(int linea, int columna, String tipo, String nombre,
                                int filas, int columnas,

                               List<List<NodoExprComun>> inicializacion) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.DECLARACION_MATRIZ;
    }
}