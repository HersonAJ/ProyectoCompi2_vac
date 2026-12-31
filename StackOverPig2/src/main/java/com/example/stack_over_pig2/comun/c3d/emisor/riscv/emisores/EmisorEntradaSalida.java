package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

// Ecall de RARS: 1 imprime entero, 11 caracter, 5 lee entero, 7 lee decimal.
public class EmisorEntradaSalida {

    private final ContextoRiscV ctx;
    private final EscritorAsm asm;
    private final AccesoOperandos acceso;

    public EmisorEntradaSalida(ContextoRiscV ctx, AccesoOperandos acceso) {
        this.ctx = ctx;
        this.asm = ctx.asm();
        this.acceso = acceso;
    }

    public void emitirImprimir(ImprimirConsola i) {
        String tipo = i.valor().tipo();
        if (TiposCanonicos.DECIMAL.equals(tipo)) {
            acceso.cargarDecimal("fa0", i.valor());
            ctx.llamarRutina("rt_imprimir_decimal");
        } else if (TiposCanonicos.BOOLEANO.equals(tipo)) {
            acceso.cargarBooleanoComoTexto("a0", i.valor());
            ctx.llamarRutina("rt_imprimir_texto");
        } else if (TiposCanonicos.TEXTO.equals(tipo)) {
            acceso.cargar("a0", i.valor());
            ctx.llamarRutina("rt_imprimir_texto");
        } else {
            acceso.cargar("a0", i.valor());
            ecall(TiposCanonicos.CARACTER.equals(tipo) ? 11 : 1);
        }
        if (i.saltoDeLinea()) {
            asm.instruccion("li a0, 10");
            ecall(11);
        }
    }

    public void emitirLeer(LeerConsola l) {
        String tipo = l.destino().tipo();
        if (TiposCanonicos.DECIMAL.equals(tipo)) {
            ecall(7); // el resultado llega en fa0
            acceso.guardarDecimal("fa0", l.destino());
            return;
        }
        if (TiposCanonicos.TEXTO.equals(tipo)) ctx.llamarRutina("rt_leer_texto");
        else if (TiposCanonicos.CARACTER.equals(tipo)) ctx.llamarRutina("rt_leer_caracter");
        else ecall(5);
        acceso.guardar("a0", l.destino());
    }

    private void ecall(int codigo) {
        asm.instruccion("li a7, " + codigo);
        asm.instruccion("ecall");
    }
}