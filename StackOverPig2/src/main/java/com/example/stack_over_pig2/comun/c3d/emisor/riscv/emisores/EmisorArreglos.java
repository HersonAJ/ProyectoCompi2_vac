package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoArreglo;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.Tamanos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoMemoria;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

// Arreglo en el heap: largo en 0, elementos desde el byte 8.
public class EmisorArreglos {

    private static final int ENCABEZADO = 8; // deja alineados los double

    private final ContextoRiscV ctx;
    private final EscritorAsm asm;
    private final AccesoOperandos acceso;
    private final AccesoMemoria memoria;

    public EmisorArreglos(ContextoRiscV ctx, AccesoOperandos acceso, AccesoMemoria memoria) {
        this.ctx = ctx;
        this.asm = ctx.asm();
        this.acceso = acceso;
        this.memoria = memoria;
    }

    public void emitirNuevo(NuevoArreglo n) {
        String tipo = tipoElemento(n.destino());
        acceso.cargar("a0", n.tamano());
        escalar("a0", Tamanos.de(tipo));
        asm.instruccion("addi a0, a0, " + ENCABEZADO);
        ctx.llamarRutina("rt_reservar");
        acceso.cargar("t0", n.tamano());
        asm.instruccion("sw t0, 0(a0)");
        acceso.guardar("a0", n.destino());
    }

    public void emitirCarga(CargaElemento c) {
        String tipo = tipoElemento(c.arreglo());
        direccion(c.arreglo(), c.indice(), tipo);
        memoria.leer(tipo, "t3", ENCABEZADO, c.destino());
    }

    public void emitirGuarda(GuardaElemento g) {
        String tipo = tipoElemento(g.arreglo());
        direccion(g.arreglo(), g.indice(), tipo);
        memoria.escribir(tipo, "t3", ENCABEZADO, g.valor());
    }

    // t3 = base + indice * tamano
    private void direccion(Operando arreglo, Operando indice, String tipo) {
        acceso.cargar("t3", arreglo);
        acceso.cargar("t4", indice);
        ctx.exigir("bnez t3", "rt_err_nulo");
        asm.instruccion("lw t5, 0(t3)"); // largo
        ctx.exigir("bltu t4, t5", "rt_err_indice");
        escalar("t4", Tamanos.de(tipo));
        asm.instruccion("add t3, t3, t4");
    }

    private void escalar(String registro, int bytes) {
        if (bytes > 1) asm.instruccion("slli " + registro + ", " + registro + ", " + Integer.numberOfTrailingZeros(bytes));
    }

    // "entero[]" -> "entero". Si el operando ya trae el tipo del elemento, se usa tal cual.
    private String tipoElemento(Operando arreglo) {
        String tipo = TiposCanonicos.canonico(arreglo.tipo());
        return tipo.endsWith("[]") ? tipo.substring(0, tipo.length() - 2) : tipo;
    }
}