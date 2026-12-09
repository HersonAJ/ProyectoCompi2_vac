package com.example.stack_over_pig2.zetariano.ast.nodos;

public record NodoAtributoZ(int linea, int columna, Visibilidad visibilidad,
                            String tipo, String nombre, int dimensiones) implements NodoASTz {
}
