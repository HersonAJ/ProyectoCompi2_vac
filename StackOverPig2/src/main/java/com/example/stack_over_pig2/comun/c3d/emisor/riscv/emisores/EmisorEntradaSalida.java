package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.A0;

// Imprimir con ecall de RARS: 1 = entero, 11 = caracter.
public class EmisorEntradaSalida {

    private final EscritorAsm asm;
    private final AccesoOperandos acceso;

    public EmisorEntradaSalida(ContextoRiscV ctx, AccesoOperandos acceso) {
        this.asm = ctx.asm();
        this.acceso = acceso;
    }

    public void emitirImprimir(ImprimirConsola i) {
        String tipo = i.valor().tipo();
        if (TiposCanonicos.TEXTO.equals(tipo)) {
            throw new UnsupportedOperationException("RISC-V: imprimir cadenas es de la fase 4");
        }
        acceso.cargar(A0, i.valor());
        ecall(TiposCanonicos.CARACTER.equals(tipo) ? 11 : 1);
        if (i.saltoDeLinea()) {
            asm.instruccion("li a0, 10");
            ecall(11);
        }
    }

    private void ecall(int codigo) {
        asm.instruccion("li a7, " + codigo);
        asm.instruccion("ecall");
    }
}
