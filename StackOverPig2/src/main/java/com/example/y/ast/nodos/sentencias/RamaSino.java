package com.example.y.ast.nodos.sentencias;

import com.example.y.ast.nodos.NodoExpr;
import com.example.y.ast.nodos.NodoSentencia;

import java.util.List;

public record RamaSino(int linea, int columna, NodoExpr condicion, List<NodoSentencia> cuerpo) { }