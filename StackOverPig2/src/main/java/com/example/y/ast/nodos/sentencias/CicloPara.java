package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.NodoSentencia;
import com.example.y.ast.nodos.TipoNodoSentencia;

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