package com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

import java.util.List;

/**
 * Llamada a un método con receptor.
 * 'destino' es null si el método no retorna nada.
 * 'funcion' es el nombre de la FuncionC3D a la que se salta (por ejemplo "Animal_hablar").
 * 'receptor' es el objeto sobre el que se llama (su dirección en el heap).
 * 'argumentos' son los argumentos adicionales (sin incluir el receptor; el emisor lo pone como primer argumento).
 * 'virtual' es true si el método se resuelve en tiempo de ejecución según la clase real del objeto.
 */
public record LlamadaMetodo(Operando destino, Operando receptor, String funcion,
                            List<Operando> argumentos, boolean virtual) implements Cuarteta {
    @Override
    public String texto() {
        String args = argumentos.stream().map(Operando::texto).collect(java.util.stream.Collectors.joining(", "));
        return (destino == null ? "" : destino.texto() + " = ")
                + (virtual ? "callv " : "call ")
                + receptor.texto() + "." + funcion + "(" + args + ")";
    }
}