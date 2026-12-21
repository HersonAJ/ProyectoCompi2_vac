package com.example.stack_over_pig2.comun.c3d.cuartetas.es;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record LeerConsola(Operando destino) implements Cuarteta {
    @Override public String texto() { return "leer " + destino.texto() + " : " + destino.tipo(); }
}