package com.example.stack_over_pig2.zetariano.ast.nodos;

import com.example.stack_over_pig2.comun.NodoAST;

import java.util.List;

public record NodoClaseZ(int linea, int columna, Visibilidad visibilidad, String nombre,
                         String superClase, List<NodoAtributoZ> atributos,
                         List<NodoConstructor> constructores,
                         List<NodoMetodo> metodos) implements NodoAST {
}
