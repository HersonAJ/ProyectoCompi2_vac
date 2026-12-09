package com.example.stack_over_pig2.zetariano.ast.nodos.sentencias;

import com.example.stack_over_pig2.zetariano.ast.nodos.NodoSentenciaZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoSentenciaZ;

import java.util.List;

public record CasoDefaultZ(int linea, int columna,
                           List<NodoSentenciaZ> cuerpo) implements NodoSentenciaZ {
    @Override
    public TipoNodoSentenciaZ tipoNodo() { return TipoNodoSentenciaZ.CASO_DEFAULT; }
}