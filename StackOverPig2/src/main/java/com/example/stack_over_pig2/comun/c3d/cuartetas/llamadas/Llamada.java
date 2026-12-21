package com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

import java.util.List;

public record Llamada(Operando destino, String funcion, List<Operando> argumentos) implements Cuarteta {
    @Override public String texto() {
        String args = argumentos.stream().map(Operando::texto).collect(java.util.stream.Collectors.joining(", "));
        return (destino == null ? "" : destino.texto() + " = ") + "call " + funcion + "(" + args + ")";
    }
}