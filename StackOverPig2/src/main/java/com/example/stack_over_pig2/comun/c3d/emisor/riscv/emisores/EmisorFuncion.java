package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.DespachadorRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.MarcoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ParametroC3D;

import java.util.Set;

// Prologo, parametros, cuerpo y epilogo.
public class EmisorFuncion {

    private final ContextoRiscV ctx;
    private final Set<String> funciones;

    public EmisorFuncion(ContextoRiscV ctx, Set<String> funciones) {
        this.ctx = ctx;
        this.funciones = funciones;
    }

    public void emitir(FuncionC3D f) {
        MarcoRiscV marco = new MarcoRiscV(f);
        EscritorAsm asm = ctx.asm();

        asm.etiqueta(Etiquetas.funcion(f.nombre()));
        prologo(marco.tamano());
        guardarParametros(f, marco);

        DespachadorRiscV despachador = new DespachadorRiscV(ctx, f, marco, funciones);
        for (Cuarteta c : f.cuartetas()) {
            asm.comentario(c.texto());
            despachador.emitir(c);
        }

        asm.etiqueta(Etiquetas.fin(f.nombre()));
        if ("main".equals(f.nombre())) {
            // main no tiene a quien regresar: termina el programa.
            asm.instruccion("li a7, 10");
            asm.instruccion("ecall");
        } else {
            epilogo(marco.tamano());
        }
    }

    // a0..a7 se copian al marco; del noveno en adelante ya estan en la pila.
    private void guardarParametros(FuncionC3D f, MarcoRiscV marco) {
        AccesoOperandos acceso = new AccesoOperandos(ctx, marco);
        int enRegistro = Math.min(f.parametros().size(), MarcoRiscV.ARGUMENTOS_EN_REGISTRO);
        for (int i = 0; i < enRegistro; i++) {
            ParametroC3D p = f.parametros().get(i);
            acceso.guardar("a" + i, new Variable(p.nombre(), p.tipo()));
        }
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

    private void epilogo(int tamano) {
        EscritorAsm asm = ctx.asm();
        if (tamano <= 2032) {
            asm.instruccion("lw ra, " + (tamano - 4) + "(sp)");
            asm.instruccion("lw fp, " + (tamano - 8) + "(sp)");
            asm.instruccion("addi sp, sp, " + tamano);
        } else {
            asm.instruccion("mv sp, fp");
            asm.instruccion("lw ra, -4(sp)");
            asm.instruccion("lw fp, -8(sp)");
        }
        asm.instruccion("ret");
    }
}
