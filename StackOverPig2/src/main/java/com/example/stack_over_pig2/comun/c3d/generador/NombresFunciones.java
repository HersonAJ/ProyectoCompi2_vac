package com.example.stack_over_pig2.comun.c3d.generador;

import java.util.List;

public final class NombresFunciones {

    private NombresFunciones() { }

    public static String de(String nombre, List<String> tiposCanonicos) {
        StringBuilder sb = new StringBuilder(nombre);
        for (String tipo : tiposCanonicos) sb.append('_').append(tipo.replace("[]", "Arr"));
        return sb.toString();
    }
}