package com.example.stack_over_pig2.comun.c3d.programa;

import java.util.List;

public record ProgramaC3D(List<FuncionC3D> funciones, List<ClaseC3D> clases, List<EstructuraC3D> estructuras) {

    public String volcar() {
        StringBuilder sb = new StringBuilder();
        for (FuncionC3D f : funciones) sb.append(f.volcar()).append('\n');
        for (ClaseC3D c : clases) sb.append(c.volcar()).append('\n');
        return sb.toString();
    }
}