package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.NodoSentencia;
import com.example.y.ast.nodos.TipoNodoSentencia;

import java.util.List;

public record Condicional(int linea, int columna,
                          NodoExpr condicion,
                          List<NodoSentencia> cuerpoSi,
                          List<RamaSino> ramasSino,
                          List<NodoSentencia> cuerpoContrario) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.CONDICIONAL;
    }
}