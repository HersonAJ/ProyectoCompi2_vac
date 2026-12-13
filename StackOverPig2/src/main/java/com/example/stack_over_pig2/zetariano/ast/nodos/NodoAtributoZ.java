package com.example.stack_over_pig2.zetariano.ast.nodos;

import com.example.stack_over_pig2.comun.NodoAST;

public record NodoAtributoZ(int linea, int columna, Visibilidad visibilidad,
                            String tipo, String nombre, int dimensiones) implements NodoAST {
}
