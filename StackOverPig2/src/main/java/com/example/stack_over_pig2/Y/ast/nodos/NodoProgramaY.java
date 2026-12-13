package com.example.stack_over_pig2.Y.ast.nodos;

import com.example.stack_over_pig2.comun.NodoAST;

import java.util.List;

public sealed interface NodoProgramaY extends NodoAST permits NodoProgramaY.Programa {

    TipoNodoEstructura tipoNodo();

    record Programa(int linea, int columna,
                    List<NodoEstructura> estructuras,
                    List<NodoFuncion> funciones) implements NodoProgramaY {
        @Override
        public TipoNodoEstructura tipoNodo() { return TipoNodoEstructura.PROGRAMA; }
    }
}
