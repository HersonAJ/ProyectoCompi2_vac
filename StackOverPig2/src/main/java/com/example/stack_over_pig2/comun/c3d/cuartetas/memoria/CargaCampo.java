package com.example.stack_over_pig2.comun.c3d.cuartetas.memoria;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record CargaCampo(Operando destino, Operando objeto, String campo) implements Cuarteta {
    @Override
    public String texto() {
        return destino.texto() + " = " + objeto.texto() + "." + campo;
    }

    @Override
    public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                "=.",
                objeto == null ? "" : objeto.texto(),
                campo == null ? "" : campo,
                destino == null ? "" : destino.texto());
    }
}