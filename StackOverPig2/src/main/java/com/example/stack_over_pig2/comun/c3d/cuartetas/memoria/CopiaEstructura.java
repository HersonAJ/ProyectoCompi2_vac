package com.example.stack_over_pig2.comun.c3d.cuartetas.memoria;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record CopiaEstructura(Operando destino, Operando fuente) implements Cuarteta {
    @Override public String texto() { return destino.texto() + " = copia " + fuente.texto(); }

    @Override public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                "copia",
                fuente == null ? "" : fuente.texto(),
                "",
                destino == null ? "" : destino.texto());
    }
}