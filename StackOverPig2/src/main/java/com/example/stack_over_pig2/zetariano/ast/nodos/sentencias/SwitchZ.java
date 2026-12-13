package com.example.stack_over_pig2.zetariano.ast.nodos.sentencias;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoSentencia;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoSentenciaZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoSentenciaZ;

import java.util.List;

public record SwitchZ(int linea, int columna, NodoExprComun expresion,
                      List<CasoSwitchZ> casos, CasoDefaultZ casoDefault) implements NodoSentenciaZ {
    @Override
    public TipoNodoSentencia tipoNodo() { return TipoNodoSentencia.SWITCH; }
}