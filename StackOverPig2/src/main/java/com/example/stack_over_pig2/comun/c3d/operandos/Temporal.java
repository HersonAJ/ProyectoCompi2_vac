package com.example.stack_over_pig2.comun.c3d.operandos;

public record Temporal(int numero, String tipo) implements Operando {

    @Override
    public String texto() {
        return "t" + numero;
    }
}
