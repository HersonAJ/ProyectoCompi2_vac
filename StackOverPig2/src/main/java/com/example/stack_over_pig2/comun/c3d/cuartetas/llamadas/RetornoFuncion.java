package com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

/** valor es null en una funcion sin retorno. */
public record RetornoFuncion(Operando valor) implements Cuarteta {
    @Override public String texto() { return valor == null ? "return" : "return " + valor.texto(); }

    @Override public Cuadruplo cuadruplo() {
        return new Cuadruplo("return", valor == null ? "" : valor.texto(), "", "");
    }
}