package com.example.stack_over_pig2.comun.c3d.cuartetas.control;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;

public record Etiqueta(int numero) implements Cuarteta {
    @Override
    public String texto() {
        return "L" + numero + ":";
    }
}
