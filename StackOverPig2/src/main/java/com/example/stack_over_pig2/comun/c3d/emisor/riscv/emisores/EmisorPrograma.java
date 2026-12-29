package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;

import java.util.LinkedHashSet;
import java.util.Set;

// Estructura del archivo .s
public class EmisorPrograma {

    private final ContextoRiscV ctx;

    public EmisorPrograma(ContextoRiscV ctx) {
        this.ctx = ctx;
    }

    public void emitir(ProgramaC3D programa) {
        FuncionC3D main = null;
        Set<String> funciones = new LinkedHashSet<>();
        for (FuncionC3D f : programa.funciones()) {
            funciones.add(f.nombre());
            if ("main".equals(f.nombre())) main = f;
        }
        if (main == null) throw new IllegalStateException("RISC-V: no hay main");

        ctx.asm().directiva(".text");
        EmisorFuncion emisor = new EmisorFuncion(ctx, funciones);
        emisor.emitir(main); // main va primero: ahi empieza RARS
        for (FuncionC3D f : programa.funciones()) {
            if (f != main) emisor.emitir(f);
        }
    }
}
