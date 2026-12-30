package com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

// Todo lo que va en .data: literales, buffers y el heap.
public class SeccionDatos {

    private static final int BYTES_HEAP = 1_048_576;

    private final Map<String, String> decimales = new LinkedHashMap<>();
    private final Map<String, String> textos = new LinkedHashMap<>();

    public String decimal(String valor) {
        return decimales.computeIfAbsent(valor, v -> "dbl_" + (decimales.size() + 1));
    }

    public String texto(String valor) {
        return textos.computeIfAbsent(valor, v -> "txt_" + (textos.size() + 1));
    }

    public void emitir(EscritorAsm asm) {
        asm.directiva(".data");
        asm.instruccion(".align 3");
        decimales.forEach((valor, etiqueta) -> asm.directiva(etiqueta + ": .double " + valor));
        textos.forEach((valor, etiqueta) -> asm.directiva(etiqueta + ": .byte " + bytesDe(valor)));
        asm.directiva("rt_vacio: .byte 0");
        asm.directiva("rt_digitos: .space 16");
        asm.instruccion(".align 2");
        asm.directiva("rt_heap_ptr: .word rt_heap");
        asm.directiva("rt_heap: .space " + BYTES_HEAP);
    }

    // Bytes UTF-8 terminados en 0: asi no hay que escapar comillas ni saltos.
    private String bytesDe(String valor) {
        StringBuilder sb = new StringBuilder();
        for (byte b : valor.getBytes(StandardCharsets.UTF_8)) sb.append(b & 0xFF).append(", ");
        return sb.append('0').toString();
    }
}