package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.Conversion;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

// destino = valor, con o sin conversion de tipo.
public class EmisorAsignacion {

    private final AccesoOperandos acceso;

    public EmisorAsignacion(AccesoOperandos acceso) {
        this.acceso = acceso;
    }

    public void emitir(AsignacionVariable a) {
        acceso.asignar(a.destino(), a.valor());
    }

    // Entre entero, caracter y decimal basta con asignar: el acceso convierte.
    public void emitirConversion(Conversion c) {
        if (TiposCanonicos.TEXTO.equals(c.destino().tipo())
                && !TiposCanonicos.TEXTO.equals(c.fuente().tipo())) {
            throw new UnsupportedOperationException("RISC-V: convertir a cadena es de la fase 4");
        }
        acceso.asignar(c.destino(), c.fuente());
    }
}