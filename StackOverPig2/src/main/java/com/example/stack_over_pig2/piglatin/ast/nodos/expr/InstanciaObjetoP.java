package com.example.stack_over_pig2.piglatin.ast.nodos.expr;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoExpr;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.piglatin.ast.nodos.TipoNodoExprP;

import java.util.List;

public record InstanciaObjetoP(int linea, int columna, String tipoClase,
                               List<NodoExprComun> argumentos, String tipoDeclarado) implements NodoExprP {

    public InstanciaObjetoP(int linea, int columna, String tipoClase, List<NodoExprComun> argumentos) {
        this(linea, columna, tipoClase, argumentos, null);
    }

    @Override public TipoNodoExpr tipoNodo() { return TipoNodoExpr.INSTANCIA_OBJETO; }
}