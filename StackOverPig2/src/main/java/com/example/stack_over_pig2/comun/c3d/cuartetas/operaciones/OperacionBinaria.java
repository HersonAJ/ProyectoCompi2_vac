package com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record OperacionBinaria(Operando destino, Operando izquierda, String operador, Operando derecha) implements Cuarteta {

    //aritmetica y comparacion
    @Override
    public String texto() {
        return destino.texto() + " = " + izquierda.texto() + " " + operador + " " + derecha.texto();
    }

    @Override
    public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                operador,
                izquierda == null ? "" : izquierda.texto(),
                derecha == null ? "" : derecha.texto(),
                destino == null ? "" : destino.texto());
    }
}