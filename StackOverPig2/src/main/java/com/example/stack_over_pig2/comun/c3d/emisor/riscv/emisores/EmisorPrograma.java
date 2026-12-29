package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;

// Estructura del archivo .s
public class EmisorPrograma {

    private final ContextoRiscV ctx;

    public EmisorPrograma(ContextoRiscV ctx) {
        this.ctx = ctx;
    }

    public void emitir(ProgramaC3D programa) {
        FuncionC3D main = null;
        for (FuncionC3D f : programa.funciones()) {
            if ("main".equals(f.nombre())) main = f;
            else throw new UnsupportedOperationException("RISC-V: funciones en fase 2: " + f.nombre());
        }
        if (main == null) throw new IllegalStateException("RISC-V: no hay main");

        ctx.asm().directiva(".text");
        new EmisorFuncion(ctx).emitir(main); // main va primero: ahi empieza RARS
    }
}
