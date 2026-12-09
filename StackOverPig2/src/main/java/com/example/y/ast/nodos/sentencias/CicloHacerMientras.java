package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.NodoSentencia;
import com.example.y.ast.nodos.TipoNodoSentencia;

import java.util.List;

public record CicloHacerMientras(int linea, int columna,
                                 List<NodoSentencia> cuerpo,
                                 NodoExpr condicion) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.CICLO_HACER_MIENTRAS;
    }
}