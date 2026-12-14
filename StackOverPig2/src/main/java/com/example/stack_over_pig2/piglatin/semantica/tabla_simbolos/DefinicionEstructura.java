package com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos;

import java.util.Map;

public record DefinicionEstructura(String nombre, Map<String, String> atributos,
                                   Map<String, Integer> dimensiones) {

    public DefinicionEstructura(String nombre, Map<String, String> atributos) {
        this(nombre, atributos, Map.of());
    }

    public int dimensionesDe(String atributo) {
        return dimensiones.getOrDefault(atributo, 0);
    }
}
