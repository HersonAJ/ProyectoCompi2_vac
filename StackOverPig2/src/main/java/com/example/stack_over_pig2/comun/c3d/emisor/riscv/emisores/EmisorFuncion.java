package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.DespachadorRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.MarcoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

// Prologo, cuerpo y epilogo.
public class EmisorFuncion {

    private final ContextoRiscV ctx;

    public EmisorFuncion(ContextoRiscV ctx) {
        this.ctx = ctx;
    }

    public void emitir(FuncionC3D f) {
        MarcoRiscV marco = new MarcoRiscV(f);
        EscritorAsm asm = ctx.asm();

        asm.etiqueta(f.nombre());
        prologo(marco.tamano());

        DespachadorRiscV despachador = new DespachadorRiscV(ctx, f, marco);
        for (Cuarteta c : f.cuartetas()) {
            asm.comentario(c.texto());
            despachador.emitir(c);
        }

        // main no tiene a quien regresar: termina el programa.
        asm.etiqueta("fin_" + f.nombre());
        asm.instruccion("li a7, 10");
        asm.instruccion("ecall");
    }

    private void prologo(int tamano) {
        EscritorAsm asm = ctx.asm();
        if (tamano <= 2032) {
            asm.instruccion("addi sp, sp, -" + tamano + "  # marco de " + tamano + " bytes");
            asm.instruccion("sw ra, " + (tamano - 4) + "(sp)");
            asm.instruccion("sw fp, " + (tamano - 8) + "(sp)");
            asm.instruccion("addi fp, sp, " + tamano);
        } else {
            // Marco grande: los inmediatos ya no alcanzan.
            asm.instruccion("sw ra, -4(sp)");
            asm.instruccion("sw fp, -8(sp)");
            asm.instruccion("mv fp, sp");
            asm.instruccion("li t6, " + tamano);
            asm.instruccion("sub sp, sp, t6");
        }
    }
}
