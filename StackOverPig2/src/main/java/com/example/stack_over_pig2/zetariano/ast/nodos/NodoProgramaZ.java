package com.example.stack_over_pig2.zetariano.ast.nodos;

import com.example.stack_over_pig2.comun.NodoAST;

import java.util.List;

public record NodoProgramaZ(int linea, int columna, String paquete,
                            List<NodoImportacionZ> importaciones,
                            NodoClaseZ clase) implements NodoAST {
}
