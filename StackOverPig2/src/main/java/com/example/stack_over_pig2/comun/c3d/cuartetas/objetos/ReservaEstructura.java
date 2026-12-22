package com.example.stack_over_pig2.comun.c3d.cuartetas.objetos;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

/** Reserva el espacio de una estructura local, con todos sus campos en cero. Los arreglos de la estructura quedan dentro de ella. */
public record ReservaEstructura(Operando destino, String estructura) implements Cuarteta {
    @Override public String texto() { return destino.texto() + " = reserva " + estructura; }

    @Override public Cuadruplo cuadruplo() {
        return new Cuadruplo(
                "reserva",
                estructura == null ? "" : estructura,
                "",
                destino == null ? "" : destino.texto());
    }
}