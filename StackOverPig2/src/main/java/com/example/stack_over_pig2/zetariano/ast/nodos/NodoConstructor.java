package com.example.stack_over_pig2.zetariano.ast.nodos;

import java.util.List;

public record NodoConstructor(int linea, int columna, Visibilidad visibilidad, String nombre,
                              List<NodoParametroZ> parametros,
                              List<NodoSentenciaZ> cuerpo) implements NodoASTz {
}
