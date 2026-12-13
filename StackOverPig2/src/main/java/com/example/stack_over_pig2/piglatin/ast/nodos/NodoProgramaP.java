package com.example.stack_over_pig2.piglatin.ast.nodos;

import com.example.stack_over_pig2.comun.NodoAST;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;

import java.util.List;

public record NodoProgramaP (int linea, int columna,
                            List<NodoImportacionP> importaciones,
                            List<NodoSentenciaComun> variablesGlobales,
                            List<NodoSentenciaComun> cuerpoMain) implements NodoAST {

}