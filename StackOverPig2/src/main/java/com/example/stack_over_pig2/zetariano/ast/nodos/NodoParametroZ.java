package com.example.stack_over_pig2.zetariano.ast.nodos;

import com.example.stack_over_pig2.comun.NodoAST;

public record NodoParametroZ(int linea, int columna, String tipo, String nombre) implements NodoAST { }

