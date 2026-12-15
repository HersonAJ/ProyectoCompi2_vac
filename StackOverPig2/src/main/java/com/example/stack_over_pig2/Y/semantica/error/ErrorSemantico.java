package com.example.stack_over_pig2.Y.semantica.error;

public record ErrorSemantico(int linea, int columna, String categoria, String mensaje) {

    @Override
    public String toString() {
        return "[" + categoria + "] línea " + linea + ", columna " + columna + ": " + mensaje;
    }
}