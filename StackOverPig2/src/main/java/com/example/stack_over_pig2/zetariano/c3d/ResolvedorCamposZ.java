package com.example.stack_over_pig2.zetariano.c3d;

import com.example.stack_over_pig2.comun.c3d.generador.ResolvedorCampos;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.Optional;

/** Atributos de las clases de Z, incluidos los heredados. Z no tiene estructuras. */
public class ResolvedorCamposZ implements ResolvedorCampos {

    private final CatalogoClasesZ clases;

    public ResolvedorCamposZ(CatalogoClasesZ clases) { this.clases = clases; }

    @Override
    public Optional<Campo> buscar(String tipoObjeto, String campo) {
        return clases.atributo(tipoObjeto, campo)
                .map(a -> new Campo(TiposCanonicos.canonico(a.tipo()) + "[]".repeat(a.dimensiones()), 0));
    }

    @Override
    public Optional<EstructuraC3D> estructura(String nombre) { return Optional.empty(); }
}