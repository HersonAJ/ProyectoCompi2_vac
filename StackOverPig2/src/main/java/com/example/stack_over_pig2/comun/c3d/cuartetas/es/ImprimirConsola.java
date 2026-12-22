package com.example.stack_over_pig2.comun.c3d.cuartetas.es;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record ImprimirConsola(Operando valor, boolean saltoDeLinea) implements Cuarteta {
    @Override public String texto() {
        return (saltoDeLinea ? "imprimirln " : "imprimir ") + valor.texto() + " : " + valor.tipo();
    }

    @Override public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                saltoDeLinea ? "imprimirln" : "imprimir",
                valor == null ? "" : valor.texto(),
                "",
                valor == null ? "" : valor.tipo());
    }
}