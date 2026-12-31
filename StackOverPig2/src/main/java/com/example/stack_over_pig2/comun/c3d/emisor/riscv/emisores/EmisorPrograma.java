package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.DisposicionRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.runtime.*;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;

import java.util.LinkedHashMap;
import java.util.Map;

// Estructura del archivo .s: funciones, rutinas y datos.
public class EmisorPrograma {

    private final ContextoRiscV ctx;

    public EmisorPrograma(ContextoRiscV ctx) {
        this.ctx = ctx;
    }

    public void emitir(ProgramaC3D programa) {
        Map<String, FuncionC3D> funciones = new LinkedHashMap<>();
        for (FuncionC3D f : programa.funciones()) funciones.put(f.nombre(), f);

        FuncionC3D main = funciones.get("main");
        if (main == null) throw new IllegalStateException("RISC-V: no hay main");
        ctx.definirDisposicion(new DisposicionRiscV(programa));

        ctx.asm().directiva(".text");
        EmisorFuncion emisor = new EmisorFuncion(ctx, funciones);
        emisor.emitir(main); // main va primero: ahi empieza RARS
        for (FuncionC3D f : programa.funciones()) {
            if (f != main) emisor.emitir(f);
        }

        if (ctx.rutinas().contains("rt_imprimir_decimal")) new RutinaImprimirDecimal().emitir(ctx.asm());
        if (ctx.rutinas().contains("rt_reservar")) new RutinaReservar().emitir(ctx.asm());
        new RutinasError().emitir(ctx.asm(), ctx.rutinas());
        new RutinasTexto().emitir(ctx.asm(), ctx.rutinas());
        new RutinasConversion().emitir(ctx.asm(), ctx.rutinas());
        new RutinasLectura().emitir(ctx.asm(), ctx.rutinas());
        ctx.datos().emitir(ctx.asm());
        ctx.disposicion().tablas().emitir(ctx.asm());
    }
}