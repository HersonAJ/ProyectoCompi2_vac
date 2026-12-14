package com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos;

import java.util.List;
import java.util.Map;

public record DefinicionClase(String nombre, String superclase,
                              Map<String, AtributoClase> atributos,
                              List<Firma> constructores, List<Firma> metodos) {
}
