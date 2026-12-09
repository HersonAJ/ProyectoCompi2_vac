package com.example.stack_over_pig2.Y.ast.nodos;

/**
 * Representa un parámetro de una función.
 *
 * Casos posibles:
 *   entero miEntero
 *   [] entero miArray           (arreglo, por referencia)
 *   {} MiEstructura miStruct    (estructura, por referencia)
 */
public sealed interface NodoParametro extends NodoASTy permits NodoParametro.Parametro {

    TipoNodoEstructura tipoNodo();

    record Parametro(int linea, int columna,
                     String tipoPrimitivo,
                     String tipoEstructura,
                     String nombre,
                     boolean esArreglo,
                     boolean esEstructura) implements NodoParametro {
        @Override
        public TipoNodoEstructura tipoNodo() { return TipoNodoEstructura.PARAMETRO; }
    }
}
