package com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria;

import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

// Bytes que ocupa cada tipo en RV32.
public final class Tamanos {

    private Tamanos() { }

    public static int de(String tipo) {
        if (TiposCanonicos.DECIMAL.equals(tipo)) return 8;
        if (TiposCanonicos.CARACTER.equals(tipo) || TiposCanonicos.BOOLEANO.equals(tipo)) return 1;
        return 4; // entero y referencias (cadenas, arreglos, objetos, null)
    }

    public static int alinear(int valor, int multiplo) {
        return (valor + multiplo - 1) / multiplo * multiplo;
    }
}
