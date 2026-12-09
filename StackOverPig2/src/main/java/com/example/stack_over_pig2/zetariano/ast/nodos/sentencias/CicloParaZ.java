package com.example.stack_over_pig2.zetariano.ast.nodos.sentencias;

import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoSentenciaZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoSentenciaZ;

import java.util.List;

public record CicloParaZ(int linea, int columna,
                         NodoSentenciaZ inicializacion,
                         NodoExprZ condicion,
                         NodoSentenciaZ actualizacion,
                         List<NodoSentenciaZ> cuerpo) implements NodoSentenciaZ {
    @Override
    public TipoNodoSentenciaZ tipoNodo() { return TipoNodoSentenciaZ.CICLO_PARA; }
}