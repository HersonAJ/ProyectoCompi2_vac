package com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos;

import com.example.stack_over_pig2.zetariano.ast.nodos.Visibilidad;

public record SimboloAtributo(String nombre, String tipo, int dimensiones, Visibilidad visibilidad, String claseDeclarante) {
}
