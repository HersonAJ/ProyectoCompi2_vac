package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.c3d.generador.CatalogoFunciones;
import com.example.stack_over_pig2.comun.c3d.generador.FirmaFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.NombresFunciones;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.List;
import java.util.Optional;

/** Las funciones importadas de .y, con los mismos nombres con que las define el generador de Y. */
public class CatalogoFuncionesPig implements CatalogoFunciones {

    private final TablaSimbolosPig tabla;

    public CatalogoFuncionesPig(TablaSimbolosPig tabla) { this.tabla = tabla; }

    @Override
    public Optional<FirmaFuncion> buscar(String nombreFuente) {
        return tabla.buscarFuncion(nombreFuente).map(def -> {
            List<String> tipos = def.parametros().stream()
                    .map(p -> TiposCanonicos.canonico(p.tipo()) + (p.dimensiones() > 0 ? "[]" : ""))
                    .toList();
            return new FirmaFuncion(NombresFunciones.de(nombreFuente, tipos), tipos,
                    TiposCanonicos.canonico(def.tipoRetorno()));
        });
    }
}