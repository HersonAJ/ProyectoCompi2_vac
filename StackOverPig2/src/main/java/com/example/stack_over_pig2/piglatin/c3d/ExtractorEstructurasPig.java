package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.c3d.programa.CampoC3D;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.DefinicionEstructura;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.ArrayList;
import java.util.List;

/** Las estructuras importadas, sin offsets ni tamaños en bytes (eso lo decide cada emisor). */
public final class ExtractorEstructurasPig {

    private ExtractorEstructurasPig() { }

    public static List<EstructuraC3D> desde(TablaSimbolosPig tabla) {
        List<EstructuraC3D> resultado = new ArrayList<>();
        for (DefinicionEstructura def : tabla.getEstructuras().values()) {
            List<CampoC3D> campos = new ArrayList<>();
            for (var campo : def.atributos().entrySet()) {
                boolean arreglo = def.dimensionesDe(campo.getKey()) > 0;
                campos.add(new CampoC3D(campo.getKey(),
                        TiposCanonicos.canonico(campo.getValue()) + (arreglo ? "[]" : ""),
                        def.tamanoDe(campo.getKey())));
            }
            resultado.add(new EstructuraC3D(def.nombre(), campos));
        }
        return resultado;
    }
}