package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;

import java.util.List;

public record RamaSino(int linea, int columna, NodoExprComun condicion, List<NodoSentenciaComun> cuerpo) { }