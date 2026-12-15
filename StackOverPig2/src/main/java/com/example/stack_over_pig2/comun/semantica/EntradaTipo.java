package com.example.stack_over_pig2.comun.semantica;

public record EntradaTipo(int id, String nombre, CategoriaTipo categoria,
                          Integer idTipoBase, String padre, int dimensiones,
                          int tamanoBytes, boolean esReferencia, String ambito) {
}