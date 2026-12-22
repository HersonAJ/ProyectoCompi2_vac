package com.example.stack_over_pig2.comun.c3d.generador;

import java.util.Optional;

/** Cada lenguaje dice qué funciones se pueden llamar y con qué firma. */
public interface CatalogoFunciones {
    Optional<FirmaFuncion> buscar(String nombreFuente);
}