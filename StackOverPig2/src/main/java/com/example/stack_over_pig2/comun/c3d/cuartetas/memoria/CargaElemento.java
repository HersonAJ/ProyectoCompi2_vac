package com.example.stack_over_pig2.comun.c3d.cuartetas.memoria;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record CargaElemento(Operando destino, Operando arreglo, Operando indice) implements Cuarteta {
    @Override
    public String texto() {
        return destino.texto() + " = " + arreglo.texto() + "[" + indice.texto() + "]";
    }

    @Override
    public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                "=[]",
                arreglo == null ? "" : arreglo.texto(),
                indice == null ? "" : indice.texto(),
                destino == null ? "" : destino.texto());
    }
}