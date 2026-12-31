package com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.analisis.Invocacion;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.analisis.OperandosRiscV;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ParametroC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.LinkedHashMap;
import java.util.Map;

// Marco: ra en -4(fp), fp anterior en -8(fp), valores desde -12(fp).
// Al fondo, 0(sp) en adelante, van las palabras 9+ de las funciones que llama.
public class MarcoRiscV {

    public static final int PALABRAS_EN_REGISTRO = 8; // a0..a7

    // Espacio de paso para partir un decimal en dos registros enteros.
    public static final Operando AUX = new Temporal(-1, TiposCanonicos.DECIMAL);

    private final Map<String, Integer> offsets = new LinkedHashMap<>();
    private final int tamano;

    public MarcoRiscV(FuncionC3D f, Map<String, FuncionC3D> funciones) {
        OperandosRiscV operandos = new OperandosRiscV();

        // Si un nombre se repite con otro tipo, se reserva el tamano mayor.
        Map<String, Integer> tamanos = new LinkedHashMap<>();
        tamanos.put(clave(AUX), 8);
        for (ParametroC3D p : f.parametros()) {
            tamanos.merge("V:" + p.nombre(), Tamanos.de(p.tipo()), Math::max);
        }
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
        usado += palabrasExtra(f, funciones) * 4;
        tamano = Tamanos.alinear(usado, 16);
    }

    // Palabras de argumento: un decimal ocupa dos.
    public static int palabras(String tipo) {
        return TiposCanonicos.DECIMAL.equals(tipo) ? 2 : 1;
    }

    private int palabrasExtra(FuncionC3D f, Map<String, FuncionC3D> funciones) {
        int max = 0;
        for (Cuarteta c : f.cuartetas()) {
            Invocacion inv = Invocacion.de(c);
            if (inv != null && funciones.containsKey(inv.funcion())) {
                int total = 0;
                for (ParametroC3D p : funciones.get(inv.funcion()).parametros()) total += palabras(p.tipo());
                max = Math.max(max, total - PALABRAS_EN_REGISTRO);
            }
        }
        return max;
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