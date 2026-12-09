package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.Y.ast.nodos.TipoNodoSentencia;

import java.util.List;

public record CicloPara(int linea, int columna,
                        String tipoInicializacion, String nombreVariable,
                        NodoExpr valorInicial, NodoExpr condicion,
                        String operadorActualizacion,
                        List<NodoSentencia> cuerpo) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.CICLO_PARA;
    }
}