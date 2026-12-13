package com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoSentencia;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoSentenciaP;

public record DeclaracionVariableP(int linea, int columna, String tipo, String nombre,
                                   NodoExprComun inicializacion) implements NodoSentenciaP {
    @Override
    public TipoNodoSentencia tipoNodo() { return TipoNodoSentencia.DECLARACION_VARIABLE; }
}