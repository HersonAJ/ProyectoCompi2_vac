package com.example.stack_over_pig2.piglatin.ast.nodos;

import com.example.stack_over_pig2.comun.NodoAST;

public record NodoImportacionP (int linea, int columna, String ruta) implements NodoAST {
}
