package com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.analisis.OperandosRiscV;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

import java.util.LinkedHashMap;
import java.util.Map;

// Marco de una funcion: ra en -4(fp), fp anterior en -8(fp), valores desde -12(fp).
public class MarcoRiscV {

    private final Map<String, Integer> offsets = new LinkedHashMap<>();
    private final int tamano;

    public MarcoRiscV(FuncionC3D f) {
        OperandosRiscV operandos = new OperandosRiscV();

        // Si un nombre se repite con otro tipo, se reserva el tamano mayor.
        Map<String, Integer> tamanos = new LinkedHashMap<>();
        for (Cuarteta c : f.cuartetas()) {
            for (Operando op : operandos.de(c)) {
                if (op instanceof Variable || op instanceof Temporal) {
                    tamanos.merge(clave(op), Tamanos.de(op.tipo()), Math::max);
                }
            }
        }

        int usado = 8; // ra y fp
        for (Map.Entry<String, Integer> e : tamanos.entrySet()) {
            usado = Tamanos.alinear(usado + e.getValue(), e.getValue());
            offsets.put(e.getKey(), -usado);
        }
        tamano = Tamanos.alinear(usado, 16);
    }

    // Una variable del usuario puede llamarse t1: el prefijo evita que choque con un temporal.
    private String clave(Operando op) {
        return (op instanceof Temporal ? "T:" : "V:") + op.texto();
    }

    public int offsetDe(Operando op) {
        Integer offset = offsets.get(clave(op));
        if (offset == null) throw new IllegalStateException("RISC-V: sin espacio en el marco: " + op.texto());
        return offset;
    }

    public int tamano() { return tamano; }
}
