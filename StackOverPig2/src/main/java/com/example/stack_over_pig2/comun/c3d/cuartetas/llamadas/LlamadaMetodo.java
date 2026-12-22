package com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

import java.util.List;

public record LlamadaMetodo(Operando destino, Operando receptor, String funcion,
                            List<Operando> argumentos, boolean virtual) implements Cuarteta {
    @Override
    public String texto() {
        String args = argumentos.stream().map(Operando::texto).collect(java.util.stream.Collectors.joining(", "));
        return (destino == null ? "" : destino.texto() + " = ")
                + (virtual ? "callv " : "call ")
                + receptor.texto() + "." + funcion + "(" + args + ")";
    }

    @Override
    public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                virtual ? "callv" : "call",
                funcion == null ? "" : funcion,
                String.valueOf(argumentos == null ? 0 : argumentos.size()),
                destino == null ? "" : destino.texto());
    }
}