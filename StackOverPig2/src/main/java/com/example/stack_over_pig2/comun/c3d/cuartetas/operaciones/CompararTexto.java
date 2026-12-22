package com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record CompararTexto(Operando destino, Operando izquierda, Operando derecha) implements Cuarteta {
    @Override
    public String texto() {
        return destino.texto() + " = iguales(" + izquierda.texto() + ", " + derecha.texto() + ")";
    }

    @Override
    public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                "iguales",
                izquierda == null ? "" : izquierda.texto(),
                derecha == null ? "" : derecha.texto(),
                destino == null ? "" : destino.texto());
    }
}