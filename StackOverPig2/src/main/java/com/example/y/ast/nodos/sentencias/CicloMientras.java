package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.NodoSentencia;
import com.example.y.ast.nodos.TipoNodoSentencia;

import java.util.List;

public record CicloMientras(int linea, int columna,
                            NodoExpr condicion,
                            List<NodoSentencia> cuerpo) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.CICLO_MIENTRAS;
    }
}