package com.example.stack_over_pig2.Y.semantica.tabla_simbolos;

import java.util.List;

public record DefinicionFuncion(String nombre, List<Parametro> parametros, String tipoRetorno) {

    public List<String> tipoParametros() {
        return parametros.stream().map(Parametro::tipo).toList();
    }
}

