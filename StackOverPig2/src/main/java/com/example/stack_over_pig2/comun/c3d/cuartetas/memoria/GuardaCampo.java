package com.example.stack_over_pig2.comun.c3d.cuartetas.memoria;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

/** objeto.campo = valor */
public record GuardaCampo(Operando objeto, String campo, Operando valor) implements Cuarteta {
    @Override public String texto() { return objeto.texto() + "." + campo + " = " + valor.texto(); }

    @Override public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                ".=",
                valor == null ? "" : valor.texto(),
                campo == null ? "" : campo,
                objeto == null ? "" : objeto.texto());
    }
}