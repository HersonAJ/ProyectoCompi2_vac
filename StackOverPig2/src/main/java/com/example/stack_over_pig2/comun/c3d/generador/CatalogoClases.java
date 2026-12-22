package com.example.stack_over_pig2.comun.c3d.generador;

import java.util.List;
import java.util.Optional;

/** Qué clases hay, cuál es su jerarquía y a qué metodo o constructor corresponde una llamada */
public interface CatalogoClases {

    Optional<MetodoResuelto> metodo(String clase, String nombre, List<String> tiposArgumentos);

    Optional<MetodoResuelto> constructor(String clase, List<String> tiposArgumentos);

    Optional<MetodoResuelto> metodoDelPadre(String clase, String nombre, List<String> tiposArgumentos);

    Optional<String> padre(String clase);

    CatalogoClases VACIO = new CatalogoClases() {
        @Override public Optional<MetodoResuelto> metodo(String c, String n, List<String> t) { return Optional.empty(); }
        @Override public Optional<MetodoResuelto> constructor(String c, List<String> t) { return Optional.empty(); }
        @Override public Optional<MetodoResuelto> metodoDelPadre(String c, String n, List<String> t) { return Optional.empty(); }
        @Override public Optional<String> padre(String clase) { return Optional.empty(); }
    };
}