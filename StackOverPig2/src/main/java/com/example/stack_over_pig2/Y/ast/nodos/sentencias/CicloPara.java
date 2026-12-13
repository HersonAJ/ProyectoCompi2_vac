package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.TipoNodoSentencia;

import java.util.List;

public record CicloPara(int linea, int columna,
                        String tipoInicializacion, String nombreVariable,
                        NodoExprComun valorInicial, NodoExprComun condicion,
                        String operadorActualizacion,
                        List<NodoSentenciaComun> cuerpo) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.CICLO_PARA;
    }
}