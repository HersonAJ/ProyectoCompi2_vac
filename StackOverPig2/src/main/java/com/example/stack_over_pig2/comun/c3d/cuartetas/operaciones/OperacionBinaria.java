package com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record OperacionBinaria(Operando destino, Operando izquierda, String operador, Operando derecha) implements Cuarteta {

    //aritmetica y comparacion
    @Override
    public String texto() {
        return destino.texto() + " = " + izquierda.texto() + " " + operador + " " + derecha.texto();
    }
}
