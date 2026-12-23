package com.example.stack_over_pig2.comun;

/** Error encontrado en un archivo importado (.y o .z). */
public record ErrorArchivo(String archivo, String tipo, int linea, int columna, String mensaje) { }