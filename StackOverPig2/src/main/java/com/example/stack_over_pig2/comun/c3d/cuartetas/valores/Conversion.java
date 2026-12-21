package com.example.stack_over_pig2.comun.c3d.cuartetas.valores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record Conversion(Operando destino, Operando fuente) implements Cuarteta {

    @Override
    public String texto() {
        return destino.texto() + " = (" + destino.tipo() + ") " + fuente.texto();
    }
}
