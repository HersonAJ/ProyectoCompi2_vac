package com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

import java.util.LinkedHashMap;
import java.util.Map;

// Literales decimales que van en .data.
public class SeccionDatos {

    private final Map<String, String> decimales = new LinkedHashMap<>();

    public String decimal(String valor) {
        return decimales.computeIfAbsent(valor, v -> "dbl_" + (decimales.size() + 1));
    }

    public void emitir(EscritorAsm asm) {
        if (decimales.isEmpty()) return;
        asm.directiva(".data");
        asm.instruccion(".align 3");
        decimales.forEach((valor, etiqueta) -> asm.directiva(etiqueta + ": .double " + valor));
    }
}