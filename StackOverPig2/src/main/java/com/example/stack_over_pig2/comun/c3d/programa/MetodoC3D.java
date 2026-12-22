package com.example.stack_over_pig2.comun.c3d.programa;

import java.util.List;

/**
 * Un metodo de una clase. 'funcion' es el nombre de su FuncionC3D. 'nombreFuente' y 'tiposParametros'
 * identifican su ranura en la tabla de métodos virtuales, así un metodo sobrescrito ocupa la misma ranura que el del padre.
 */
public record MetodoC3D(String nombreFuente, String funcion, List<String> tiposParametros, boolean privado) { }