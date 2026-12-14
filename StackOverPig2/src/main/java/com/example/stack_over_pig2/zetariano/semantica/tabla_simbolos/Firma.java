package com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos;

import com.example.stack_over_pig2.zetariano.ast.nodos.Visibilidad;

import java.util.List;

public record Firma(String nombre, List<Parametro> parametros, String tipoRetorno,
                    Visibilidad visibilidad, boolean esOverride, String claseDeclarante) {

    public List<String> tiposParametros() {
        return parametros.stream().map(Parametro::tipo).toList();
    }
}
