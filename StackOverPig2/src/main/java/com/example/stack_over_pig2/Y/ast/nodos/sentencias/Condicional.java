package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.TipoNodoSentencia;

import java.util.List;

public record Condicional(int linea, int columna,
                          NodoExprComun condicion,
                          List<NodoSentenciaComun> cuerpoSi,
                          List<RamaSino> ramasSino,
                          List<NodoSentenciaComun> cuerpoContrario) implements NodoSentencia {
    @Override
    public TipoNodoSentencia tipoNodo() {
        return TipoNodoSentencia.CONDICIONAL;
    }
}