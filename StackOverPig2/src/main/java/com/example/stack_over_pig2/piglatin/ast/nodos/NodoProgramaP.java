package com.example.stack_over_pig2.piglatin.ast.nodos;

import java.util.List;

public record NodoProgramaP (int linea, int columna,
                            List<NodoImportacionP> importaciones,
                            List<NodoSentenciaP> variablesGlobales,
                            List<NodoSentenciaP> cuerpoMain) implements NodoASTpig {

}