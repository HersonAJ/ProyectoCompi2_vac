package com.example.stack_over_pig2.comun.c3d.cuartetas.memoria;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record CargarCampo(Operando destino, Operando objeto, String campo) implements Cuarteta {
    @Override
    public String texto() {
        return destino.texto() + " = " + objeto.texto() + "." + campo;
    }
}
