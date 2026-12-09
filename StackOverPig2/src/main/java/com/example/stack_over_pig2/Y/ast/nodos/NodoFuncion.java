package com.example.stack_over_pig2.Y.ast.nodos;

import java.util.List;

public sealed interface NodoFuncion extends NodoASTy permits NodoFuncion.Funcion {

    TipoNodoEstructura tipoNodo();

    record Funcion(int linea, int columna,
                   String nombre,
                   List<NodoParametro> parametros,
                   String tipoRetorno,
                   List<NodoSentencia> cuerpo) implements NodoFuncion {
        @Override
        public TipoNodoEstructura tipoNodo() { return TipoNodoEstructura.FUNCION; }
    }
}
