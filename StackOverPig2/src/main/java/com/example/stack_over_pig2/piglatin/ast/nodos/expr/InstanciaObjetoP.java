package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

import java.util.List;

public record InstanciaObjetoP(int linea, int columna, String tipoClase,
                               List<NodoExprP> argumentos, String tipoDeclarado) implements NodoExprP {

    public InstanciaObjetoP(int linea, int columna, String tipoClase, List<NodoExprP> argumentos) {
        this(linea, columna, tipoClase, argumentos, null);
    }

    @Override public TipoNodoExprP tipoNodo() { return TipoNodoExprP.INSTANCIA_OBJETO; }
}