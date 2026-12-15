package com.example.stack_over_pig2.comun.semantica;

public record EntradaSimbolo(int id, String nombre, Categoria categoria,
                             String tipo, int numParametros,
                             String ambito, int alcance,
                             int linea, int columna, String detalle) {

    public EntradaSimbolo(int id, String nombre, Categoria categoria,
                          String tipo, int numParametros,
                          String ambito, int alcance) {
        this(id, nombre, categoria, tipo, numParametros, ambito, alcance, 0, 0, null);
    }
}