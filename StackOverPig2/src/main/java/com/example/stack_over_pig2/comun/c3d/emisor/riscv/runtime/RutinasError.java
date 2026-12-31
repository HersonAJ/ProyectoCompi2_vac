package com.example.stack_over_pig2.comun.c3d.emisor.riscv.runtime;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

import java.util.Map;
import java.util.Set;

// Errores de ejecucion: imprimen el motivo y terminan con codigo 1.
public class RutinasError {

    private static final Map<String, String> MENSAJES = Map.of(
            "rt_err_nulo", "se uso un objeto, estructura o arreglo nulo",
            "rt_err_indice", "indice fuera del arreglo",
            "rt_err_division", "division entre cero");

    public void emitir(EscritorAsm asm, Set<String> pedidas) {
        for (String nombre : pedidas) {
            String mensaje = MENSAJES.get(nombre);
            if (mensaje == null) continue;
            asm.directiva(".data");
            asm.directiva(nombre + "_msg: .string \"\\nError de ejecucion: " + mensaje + "\\n\"");
            asm.directiva(".text");
            asm.etiqueta(nombre);
            asm.instruccion("la a0, " + nombre + "_msg");
            asm.instruccion("li a7, 4");
            asm.instruccion("ecall");
            asm.instruccion("li a0, 1");
            asm.instruccion("li a7, 93");
            asm.instruccion("ecall");
        }
    }
}