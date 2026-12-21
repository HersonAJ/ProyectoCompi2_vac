package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.AtributoClase;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.DefinicionEstructura;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.Optional;

/** Tipo canónico de un campo (con "[]" si es arreglo) y tamaño del arreglo cuando es de tamaño fijo. */
public class ResolvedorCampos {

    public record Campo(String tipo, int tamano) { }

    private final TablaSimbolosPig tabla;

    public ResolvedorCampos(TablaSimbolosPig tabla) { this.tabla = tabla; }

    public Optional<Campo> buscar(String tipoObjeto, String campo) {
        Optional<DefinicionEstructura> estructura = tabla.buscarEstructura(tipoObjeto);
        if (estructura.isPresent()) {
            DefinicionEstructura def = estructura.get();
            String tipo = def.atributos().get(campo);
            if (tipo == null) return Optional.empty();
            return Optional.of(new Campo(conCorchetes(tipo, def.dimensionesDe(campo)), def.tamanoDe(campo)));
        }
        for (String clase : tabla.cadenaDe(tipoObjeto)) {          // incluye atributos heredados
            var def = tabla.buscarClase(clase);
            if (def.isEmpty()) continue;
            AtributoClase a = def.get().atributos().get(campo);
            if (a != null) return Optional.of(new Campo(conCorchetes(a.tipo(), a.dimensiones()), 0));
        }
        return Optional.empty();
    }

    private String conCorchetes(String tipo, int dimensiones) {
        return TiposCanonicos.canonico(tipo) + (dimensiones > 0 ? "[]" : "");
    }
}