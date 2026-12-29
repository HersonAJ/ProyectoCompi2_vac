package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;

import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.T0;

// destino = valor
public class EmisorAsignacion {

    private final AccesoOperandos acceso;

    public EmisorAsignacion(AccesoOperandos acceso) {
        this.acceso = acceso;
    }

    public void emitir(AsignacionVariable a) {
        acceso.cargar(T0, a.valor());
        acceso.guardar(T0, a.destino());
    }
}
