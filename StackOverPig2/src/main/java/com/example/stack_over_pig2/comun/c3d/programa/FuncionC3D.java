package com.example.stack_over_pig2.comun.c3d.programa;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;

import java.util.List;

public record FuncionC3D(String nombre, List<ParametroC3D> parametros, String tipoRetorno,
                         List<Cuarteta> cuartetas) {

    //impresion de prueba
    public String volcar() {
        StringBuilder sb = new StringBuilder();
        sb.append(tipoRetorno).append(' ').append(nombre).append('(');
        for (int i= 0; i < parametros.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(parametros.get(i).tipo()).append(' ').append(parametros.get(i).nombre());
        }
        sb.append("):\n");
        for (Cuarteta c : cuartetas)
            sb.append("  ").append(c.texto()).append('\n');
        return sb.toString();
    }
}
