package com.example.stack_over_pig2.comun.c3d.cuartetas.objetos;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record NuevoArreglo(Operando destino, String tipoElemento, Operando tamano) implements Cuarteta {
    @Override public String texto() {
        return destino.texto() + " = nuevo " + tipoElemento + "[" + tamano.texto() + "]";
    }
}