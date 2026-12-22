package com.example.stack_over_pig2.comun.c3d.generador;

import java.util.List;

/** Un solo criterio de nombres para definir y para llamar: nombre_tipo1_tipo2 (los arreglos terminan en Arr). */
public final class NombresFunciones {

    private NombresFunciones() { }

    public static String de(String nombre, List<String> tiposCanonicos) {
        StringBuilder sb = new StringBuilder(nombre);
        for (String tipo : tiposCanonicos) sb.append('_').append(tipo.replace("[]", "Arr"));
        return sb.toString();
    }
}