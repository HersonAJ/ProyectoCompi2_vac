package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;

import java.util.Optional;

/** Qué campos tiene una estructura o clase y de qué tipo (con "[]" si es arreglo). */
public interface ResolvedorCampos {

    record Campo(String tipo, int tamano) { }

    Optional<Campo> buscar(String tipoObjeto, String campo);

    Optional<EstructuraC3D> estructura(String nombre);

    default boolean esEstructura(String nombre) { return estructura(nombre).isPresent(); }
}