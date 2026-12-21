package com.example.stack_over_pig2.comun.c3d.cuartetas.control;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;

//goto
public record Salto(int etiqueta) implements Cuarteta {
    @Override
    public String texto() {
        return "goto L" + etiqueta;
    }
}
