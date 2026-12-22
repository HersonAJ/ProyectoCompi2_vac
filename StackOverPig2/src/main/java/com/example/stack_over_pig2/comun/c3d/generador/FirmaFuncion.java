package com.example.stack_over_pig2.comun.c3d.generador;

import java.util.List;

/** Firma de una función tal como la ve quien la llama. 'nombre' ya incluye los tipos de los parámetros. */
public record FirmaFuncion(String nombre, List<String> tiposParametros, String tipoRetorno) { }