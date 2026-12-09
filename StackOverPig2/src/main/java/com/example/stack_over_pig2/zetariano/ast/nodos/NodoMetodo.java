package com.example.stack_over_pig2.zetariano.ast.nodos;

import java.util.List;

public record NodoMetodo(int linea, int columna, boolean esOverride, Visibilidad visibilidad,
                         String nombre, List<NodoParametroZ> parametros,
                         String tipoRetorno, List<NodoSentenciaZ> cuerpo) implements NodoASTz {
}
