package com.example.stack_over_pig2.comun.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.TipoNodoSentencia;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoSentenciaP;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoSentenciaZ;

import java.util.List;

public record CicloHacerMientras(int linea, int columna,
                                 List<NodoSentenciaComun> cuerpo,
                                 NodoExprComun condicion)
        implements NodoSentencia, NodoSentenciaZ, NodoSentenciaP {

    @Override
    public TipoNodoSentencia tipoNodo() { return TipoNodoSentencia.CICLO_HACER_MIENTRAS; }
}