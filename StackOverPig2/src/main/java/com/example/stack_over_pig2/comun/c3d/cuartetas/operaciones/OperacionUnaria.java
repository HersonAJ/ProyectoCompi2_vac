package com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record OperacionUnaria(Operando destino, String operador, Operando operando) implements Cuarteta {

    @Override
    public String texto() {
        return destino.texto() + " = " + operador + operando.texto();
    }

    @Override
    public Cuadruplo cuadruplo() {
        String op = "-".equals(operador) ? "menos" : operador;
        return new Cuadruplo(
                op,
                operando == null ? "" : operando.texto(),
                "",
                destino == null ? "" : destino.texto());
    }
}