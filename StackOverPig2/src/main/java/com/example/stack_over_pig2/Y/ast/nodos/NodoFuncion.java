package com.example.stack_over_pig2.Y.ast.nodos;

import com.example.stack_over_pig2.comun.NodoAST;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;

import java.util.List;

public sealed interface NodoFuncion extends NodoAST permits NodoFuncion.Funcion {

    TipoNodoEstructura tipoNodo();

    record Funcion(int linea, int columna,
                   String nombre,
                   List<NodoParametro> parametros,
                   String tipoRetorno,
                   List<NodoSentenciaComun> cuerpo) implements NodoFuncion {
        @Override
        public TipoNodoEstructura tipoNodo() { return TipoNodoEstructura.FUNCION; }
    }
}
