package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.Y.ast.nodos.TipoNodoSentencia;

import java.util.List;

public record Elegir(int linea, int columna, NodoExpr expresion,
                     List<CasoElegir> casos, SiempreElegir siempre) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.ELEGIR;
    }
}