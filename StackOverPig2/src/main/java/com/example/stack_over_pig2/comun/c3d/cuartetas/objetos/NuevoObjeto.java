package com.example.stack_over_pig2.comun.c3d.cuartetas.objetos;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record NuevoObjeto(Operando destino, String clase) implements Cuarteta {
    @Override public String texto() { return destino.texto() + " = nuevo " + clase; }

    @Override public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                "nuevo",
                clase == null ? "" : clase,
                "",
                destino == null ? "" : destino.texto());
    }
}