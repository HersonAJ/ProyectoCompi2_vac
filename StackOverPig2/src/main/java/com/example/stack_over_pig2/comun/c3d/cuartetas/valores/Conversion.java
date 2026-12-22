package com.example.stack_over_pig2.comun.c3d.cuartetas.valores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record Conversion(Operando destino, Operando fuente) implements Cuarteta {

    @Override
    public String texto() {
        return destino.texto() + " = (" + destino.tipo() + ") " + fuente.texto();
    }

    @Override
    public Cuadruplo cuadruplo() {
        String op = destino == null || destino.tipo() == null ? "(cast)" : "(" + destino.tipo() + ")";
        return new Cuadruplo(
                op,
                fuente == null ? "" : fuente.texto(),
                "",
                destino == null ? "" : destino.texto());
    }
}