package com.example.stack_over_pig2.zetariano.ast.nodos.expr;

import com.example.stack_over_pig2.zetariano.ast.nodos.NodoExprZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.TipoNodoExprZ;

public record AccesoAtributoZ(int linea, int columna, NodoExprZ objeto, String atributo) implements NodoExprZ {
    @Override
    public TipoNodoExprZ tipoNodo() { return TipoNodoExprZ.ACCESO_ATRIBUTO; }
}
