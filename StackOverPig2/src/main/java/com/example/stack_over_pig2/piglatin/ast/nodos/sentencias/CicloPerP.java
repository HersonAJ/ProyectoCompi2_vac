package com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.TipoNodoSentencia;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoSentenciaP;

import java.util.List;

public record CicloPerP(int linea, int columna, NodoSentenciaComun inicializacion,
                        NodoExprComun condicion, NodoSentenciaComun actualizacion,
                        List<NodoSentenciaComun> cuerpo) implements NodoSentenciaP {
    @Override
    public TipoNodoSentencia tipoNodo() { return TipoNodoSentencia.CICLO_PER; }
}
