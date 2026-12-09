package com.example.stack_over_pig2.Y.ast.nodos.sentencias;

import com.example.stack_over_pig2.Y.ast.nodos.NodoExpr;
import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;

import java.util.List;

public record RamaSino(int linea, int columna, NodoExpr condicion, List<NodoSentencia> cuerpo) { }