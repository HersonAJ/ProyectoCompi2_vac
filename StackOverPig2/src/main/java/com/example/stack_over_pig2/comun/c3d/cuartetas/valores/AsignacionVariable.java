package com.example.stack_over_pig2.comun.c3d.cuartetas.valores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record AsignacionVariable(Operando destino, Operando valor) implements Cuarteta {
    @Override
    public String texto() {
        return destino.texto() + " = " + valor.texto();
    }

    @Override
    public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                "=",
                valor == null ? "" : valor.texto(),
                "",
                destino == null ? "" : destino.texto());
    }
}