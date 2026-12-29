package com.example.stack_over_pig2.comun.c3d.emisor.riscv;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores.EmisorPrograma;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;

// Punto de entrada: ProgramaC3D -> ensamblador RV32. Usar una instancia por traduccion.
public class EmisorRiscV {

    public String emitir(ProgramaC3D programa) {
        ContextoRiscV ctx = new ContextoRiscV();
        new EmisorPrograma(ctx).emitir(programa);
        return ctx.asm().texto();
    }
}
