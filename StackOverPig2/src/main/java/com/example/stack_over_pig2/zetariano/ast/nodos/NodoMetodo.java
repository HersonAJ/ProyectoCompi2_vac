package com.example.stack_over_pig2.zetariano.ast.nodos;

import com.example.stack_over_pig2.comun.NodoAST;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;

import java.util.List;

public record NodoMetodo(int linea, int columna, boolean esOverride, Visibilidad visibilidad,
                         String nombre, List<NodoParametroZ> parametros,
                         String tipoRetorno, List<NodoSentenciaComun> cuerpo) implements NodoAST {
}
