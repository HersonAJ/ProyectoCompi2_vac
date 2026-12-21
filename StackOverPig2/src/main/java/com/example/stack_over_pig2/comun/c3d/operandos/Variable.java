package com.example.stack_over_pig2.comun.c3d.operandos;

public record Variable(String nombre, String tipo) implements Operando {
    @Override
    public String texto() { return nombre; }
}
