package com.example.stack_over_pig2.comun.c3d.cuartetas.memoria;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

/** arreglo[indice] = valor */
public record GuardaElemento(Operando arreglo, Operando indice, Operando valor) implements Cuarteta {
    @Override public String texto() {
        return arreglo.texto() + "[" + indice.texto() + "] = " + valor.texto();
    }

    @Override public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                "[]=",
                valor == null ? "" : valor.texto(),
                indice == null ? "" : indice.texto(),
                arreglo == null ? "" : arreglo.texto());
    }
}