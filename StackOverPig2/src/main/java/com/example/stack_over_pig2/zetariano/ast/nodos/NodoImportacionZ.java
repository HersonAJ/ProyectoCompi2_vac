package com.example.stack_over_pig2.zetariano.ast.nodos;

import com.example.stack_over_pig2.comun.NodoAST;

public record NodoImportacionZ(int linea, int columna, String nombre, boolean comodin) implements NodoAST {

}
