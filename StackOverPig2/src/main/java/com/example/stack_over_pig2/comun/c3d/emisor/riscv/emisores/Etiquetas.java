package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

// Nombres de etiqueta de las funciones.
final class Etiquetas {

    private Etiquetas() { }

    // El prefijo evita que una funcion llamada "add" o "L1" choque con el ensamblador.
    static String funcion(String nombre) { return "main".equals(nombre) ? nombre : "fn_" + nombre; }

    static String fin(String nombre) { return "fin_" + funcion(nombre); }
}
