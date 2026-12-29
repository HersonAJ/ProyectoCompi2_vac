package com.example.stack_over_pig2.comun.c3d.emisor.riscv;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.SeccionDatos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

// Datos que comparten todos los emisores.
public class ContextoRiscV {

    private final EscritorAsm asm = new EscritorAsm();
    private final SeccionDatos datos = new SeccionDatos();
    private int siguienteEtiqueta = 1;
    private boolean usaImprimirDecimal;

    public EscritorAsm asm() { return asm; }

    public SeccionDatos datos() { return datos; }

    // Etiqueta propia del emisor; no choca con las L<n> del C3D.
    public String nuevaEtiqueta(String prefijo) { return prefijo + "_" + siguienteEtiqueta++; }

    public void pedirImprimirDecimal() { usaImprimirDecimal = true; }

    public boolean usaImprimirDecimal() { return usaImprimirDecimal; }
}