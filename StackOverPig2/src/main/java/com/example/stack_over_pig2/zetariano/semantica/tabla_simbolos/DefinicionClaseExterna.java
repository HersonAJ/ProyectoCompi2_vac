package com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos;

import com.example.stack_over_pig2.zetariano.ast.nodos.Visibilidad;

import java.util.List;
import java.util.Map;

public record DefinicionClaseExterna(String nombre, String superclase,
                                     Visibilidad visibilidad, String paquete,
                                     Map<String, SimboloAtributo> atributos,
                                     Map<String, List<Firma>> constructores,
                                     Map<String, List<Firma>> metodos) {
}
