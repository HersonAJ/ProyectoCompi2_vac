package com.example.stack_over_pig2.comun.c3d.cuartetas.memoria;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record DireccionDe(Operando destino, Operando origen) implements Cuarteta {
    @Override public String texto() { return destino.texto() + " = &" + origen.texto(); }

    @Override public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                "&",
                origen == null ? "" : origen.texto(),
                "",
                destino == null ? "" : destino.texto());
    }
}