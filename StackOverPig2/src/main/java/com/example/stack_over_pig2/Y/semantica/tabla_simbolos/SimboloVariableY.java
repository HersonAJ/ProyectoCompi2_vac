package com.example.stack_over_pig2.Y.semantica.tabla_simbolos;

import java.util.List;

public record SimboloVariableY(String nombre,
                               String tipo,
                               boolean esArreglo,
                               int dimensiones,
                               boolean esEstructura,
                               String tipoEstructura,
                               List<Integer> tamanos,
                               boolean esReferencia) {
}
