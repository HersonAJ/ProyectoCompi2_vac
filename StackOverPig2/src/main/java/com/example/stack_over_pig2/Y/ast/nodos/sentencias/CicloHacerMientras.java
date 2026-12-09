package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.Y.ast.nodos.TipoNodoSentencia;

import java.util.List;

public record CicloHacerMientras(int linea, int columna,
                                 List<NodoSentencia> cuerpo,
                                 NodoExpr condicion) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.CICLO_HACER_MIENTRAS;
    }
}