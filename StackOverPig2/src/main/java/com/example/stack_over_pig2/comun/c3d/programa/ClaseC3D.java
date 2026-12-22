package com.example.stack_over_pig2.comun.c3d.programa;

import java.util.List;

/** Atributos propios de la clase (sin los del padre ni offsets) y sus métodos. Los emisores arman la disposición. */
public record ClaseC3D(String nombre, String padre, List<CampoC3D> atributos, List<MetodoC3D> metodos) {

    public String volcar() {
        StringBuilder sb = new StringBuilder("clase " + nombre + (padre == null ? "" : " extiende " + padre) + "\n");
        for (CampoC3D a : atributos) sb.append("  atributo ").append(a.tipo()).append(' ').append(a.nombre()).append('\n');
        for (MetodoC3D m : metodos) sb.append("  método ").append(m.privado() ? "privado " : "").append(m.funcion()).append('\n');
        return sb.toString();
    }
}