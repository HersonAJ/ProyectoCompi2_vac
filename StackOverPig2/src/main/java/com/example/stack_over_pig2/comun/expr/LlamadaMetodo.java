package com.example.stack_over_pig2.comun.expr;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.TipoNodoExpr;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoExprP;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;

import java.util.List;

public record LlamadaMetodo(int linea, int columna, NodoExprComun objeto,
                            String nombre, List<NodoExprComun> argumentos)
        implements NodoExpr, NodoExprZ, NodoExprComun {

    @Override
    public TipoNodoExpr tipoNodo() { return TipoNodoExpr.LLAMADA_METODO; }
}