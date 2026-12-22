package com.example.stack_over_pig2.comun.c3d.generador;

import java.util.List;

/** 'funcion' es el nombre de la función en el C3D. 'virtual' es false para constructores y métodos privados. */
public record MetodoResuelto(String funcion, List<String> tiposParametros, String tipoRetorno, boolean virtual) { }