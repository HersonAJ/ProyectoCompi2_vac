package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.c3d.generador.ResolvedorCampos;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.AtributoClase;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.Optional;

/** Campos de estructuras y clases importadas, tomados de TablaSimbolosPig. */
public class ResolvedorCamposPig implements ResolvedorCampos {

    private final TablaSimbolosPig tabla;

    public ResolvedorCamposPig(TablaSimbolosPig tabla) { this.tabla = tabla; }

    @Override
    public Optional<Campo> buscar(String tipoObjeto, String campo) {
        Optional<EstructuraC3D> estructura = estructura(tipoObjeto);
        if (estructura.isPresent()) {
            return estructura.get().campos().stream()
                    .filter(c -> c.nombre().equals(campo))
                    .map(c -> new Campo(c.tipo(), c.tamano()))
                    .findFirst();
        }
        for (String clase : tabla.cadenaDe(tipoObjeto)) {          // incluye atributos heredados
            var def = tabla.buscarClase(clase);
            if (def.isEmpty()) continue;
            AtributoClase a = def.get().atributos().get(campo);
            if (a != null) {
                return Optional.of(new Campo(TiposCanonicos.canonico(a.tipo()) + (a.dimensiones() > 0 ? "[]" : ""), 0));
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<EstructuraC3D> estructura(String nombre) {
        return tabla.buscarEstructura(nombre).map(ExtractorEstructurasPig::convertir);
    }
}