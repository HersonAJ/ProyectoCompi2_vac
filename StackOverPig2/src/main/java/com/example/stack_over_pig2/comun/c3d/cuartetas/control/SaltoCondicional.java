package com.example.stack_over_pig2.comun.c3d.cuartetas.control;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

public record SaltoCondicional(Operando izquierda, String operador, Operando derecha, int etiqueta) implements Cuarteta {
    @Override
    public String texto() {
        return "if " + izquierda.texto() + " " + operador + " " + derecha.texto() + " goto L" + etiqueta;
    }
}
