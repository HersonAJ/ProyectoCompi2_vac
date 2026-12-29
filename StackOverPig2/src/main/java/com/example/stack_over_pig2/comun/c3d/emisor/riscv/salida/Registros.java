package com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida;

// Registros que usa el emisor.
public final class Registros {
    public static final String T0 = "t0";   // primer operando y resultado
    public static final String T1 = "t1";   // segundo operando
    public static final String T6 = "t6";   // reservado para offsets grandes
    public static final String A0 = "a0";
    public static final String A7 = "a7";   // codigo del ecall en RARS

    private Registros() { }
}
