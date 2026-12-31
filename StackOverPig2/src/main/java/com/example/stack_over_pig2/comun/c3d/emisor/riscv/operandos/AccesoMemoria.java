package com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.Tamanos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

// Lee y escribe en el heap la posicion offset(registro), segun el tipo guardado alli.
public class AccesoMemoria {

    private final EscritorAsm asm;
    private final AccesoOperandos acceso;

    public AccesoMemoria(ContextoRiscV ctx, AccesoOperandos acceso) {
        this.asm = ctx.asm();
        this.acceso = acceso;
    }

    public void leer(String tipo, String base, int offset, Operando destino) {
        String direccion = offset + "(" + base + ")";
        if (TiposCanonicos.DECIMAL.equals(tipo)) {
            asm.instruccion("fld ft0, " + direccion);
            acceso.guardarDecimal("ft0", destino);
        } else {
            asm.instruccion((Tamanos.de(tipo) == 1 ? "lbu" : "lw") + " t0, " + direccion);
            acceso.guardar("t0", destino);
        }
    }

    public void escribir(String tipo, String base, int offset, Operando valor) {
        String direccion = offset + "(" + base + ")";
        if (TiposCanonicos.DECIMAL.equals(tipo)) {
            acceso.cargarDecimal("ft0", valor);
            asm.instruccion("fsd ft0, " + direccion);
        } else {
            acceso.cargar("t0", valor);
            asm.instruccion((Tamanos.de(tipo) == 1 ? "sb" : "sw") + " t0, " + direccion);
        }
    }
}