package com.example.stack_over_pig2.comun.c3d.emisor.riscv;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

// Datos que comparten todos los emisores.
public class ContextoRiscV {

    private final EscritorAsm asm = new EscritorAsm();
    private int siguienteEtiqueta = 1;

    public EscritorAsm asm() { return asm; }

    // Etiqueta propia del emisor; no choca con las L<n> del C3D.
    public String nuevaEtiqueta(String prefijo) { return prefijo + "_" + siguienteEtiqueta++; }
}
