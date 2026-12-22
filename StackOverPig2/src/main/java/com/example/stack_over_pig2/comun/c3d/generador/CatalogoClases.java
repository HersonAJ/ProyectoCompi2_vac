package com.example.stack_over_pig2.comun.c3d.generador;

import java.util.List;
import java.util.Optional;

/** Qué clases hay, cuál es su jerarquía y a qué método o constructor corresponde una llamada. Las sobrecargas se resuelven aquí. */
public interface CatalogoClases {

    Optional<MetodoResuelto> metodo(String clase, String nombre, List<String> tiposArgumentos);

    /** Constructor de la clase, o el predeterminado (sin parámetros) si no declara ninguno. */
    Optional<MetodoResuelto> constructor(String clase, List<String> tiposArgumentos);

    /** Método de la superclase de 'clase' (para super.metodo()). */
    Optional<MetodoResuelto> metodoDelPadre(String clase, String nombre, List<String> tiposArgumentos);

    Optional<String> padre(String clase);

    /** Para Y, que no tiene clases. */
    CatalogoClases VACIO = new CatalogoClases() {
        @Override public Optional<MetodoResuelto> metodo(String c, String n, List<String> t) { return Optional.empty(); }
        @Override public Optional<MetodoResuelto> constructor(String c, List<String> t) { return Optional.empty(); }
        @Override public Optional<MetodoResuelto> metodoDelPadre(String c, String n, List<String> t) { return Optional.empty(); }
        @Override public Optional<String> padre(String clase) { return Optional.empty(); }
    };
}