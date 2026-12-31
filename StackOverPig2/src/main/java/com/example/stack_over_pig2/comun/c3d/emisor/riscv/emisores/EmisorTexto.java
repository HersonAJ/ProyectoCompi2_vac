package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.CompararTexto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.Concatenar;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.Conversion;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

// Cargan los argumentos, llaman a la rutina y guardan a0.
public class EmisorTexto {

    private final ContextoRiscV ctx;
    private final AccesoOperandos acceso;

    public EmisorTexto(ContextoRiscV ctx, AccesoOperandos acceso) {
        this.ctx = ctx;
        this.acceso = acceso;
    }

    public void emitirConcatenar(Concatenar c) {
        acceso.cargar("a0", c.izquierda());
        acceso.cargar("a1", c.derecha());
        ctx.llamarRutina("rt_concatenar");
        acceso.guardar("a0", c.destino());
    }

    public void emitirComparar(CompararTexto c) {
        acceso.cargar("a0", c.izquierda());
        acceso.cargar("a1", c.derecha());
        ctx.llamarRutina("rt_comparar");
        acceso.guardar("a0", c.destino());
    }

    public void emitirConversion(Conversion c) {
        String tipo = c.fuente().tipo();
        if (TiposCanonicos.DECIMAL.equals(tipo)) {
            acceso.cargarDecimal("fa0", c.fuente());
            ctx.llamarRutina("rt_decimal_a_texto");
        } else if (TiposCanonicos.BOOLEANO.equals(tipo)) {
            acceso.cargarBooleanoComoTexto("a0", c.fuente());
        } else {
            acceso.cargar("a0", c.fuente());
            ctx.llamarRutina(TiposCanonicos.CARACTER.equals(tipo) ? "rt_caracter_a_texto" : "rt_entero_a_texto");
        }
        acceso.guardar("a0", c.destino());
    }
}