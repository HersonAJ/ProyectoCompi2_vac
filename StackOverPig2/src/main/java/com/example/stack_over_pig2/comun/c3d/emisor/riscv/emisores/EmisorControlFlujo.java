package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.T0;
import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.T1;

// Etiquetas y saltos.
public class EmisorControlFlujo {

    private final ContextoRiscV ctx;
    private final EscritorAsm asm;
    private final AccesoOperandos acceso;
    private final FuncionC3D funcion;

    public EmisorControlFlujo(ContextoRiscV ctx, AccesoOperandos acceso, FuncionC3D funcion) {
        this.ctx = ctx;
        this.asm = ctx.asm();
        this.acceso = acceso;
        this.funcion = funcion;
    }

    public void emitirEtiqueta(Etiqueta e) { asm.etiqueta("L" + e.numero()); }

    public void emitirSalto(Salto s) { asm.instruccion("j L" + s.etiqueta()); }

    public void emitirSaltoCondicional(SaltoCondicional s) {
        boolean decimal = AccesoOperandos.esDecimal(s.izquierda()) || AccesoOperandos.esDecimal(s.derecha());
        if (decimal) {
            // No hay saltos sobre registros f: se compara a t0 y se pregunta si dio 1.
            acceso.cargarDecimal("ft0", s.izquierda());
            acceso.cargarDecimal("ft1", s.derecha());
            EmisorAritmetica.compararDecimales(asm, s.operador());
            saltar("bne", "beq", "t0, zero", s.etiqueta());
        } else {
            acceso.cargar(T0, s.izquierda());
            acceso.cargar(T1, s.derecha());
            saltar(rama(s.operador()), rama(contrario(s.operador())), "t0, t1", s.etiqueta());
        }
    }

    // Un salto condicional llega a unos 4 KB. En funciones grandes se invierte y se usa j.
    private void saltar(String rama, String inversa, String registros, int etiqueta) {
        if (funcion.cuartetas().size() <= 100) {
            asm.instruccion(rama + " " + registros + ", L" + etiqueta);
        } else {
            String sigue = ctx.nuevaEtiqueta("sigue");
            asm.instruccion(inversa + " " + registros + ", " + sigue);
            asm.instruccion("j L" + etiqueta);
            asm.etiqueta(sigue);
        }
    }

    private String rama(String operador) {
        return switch (operador) {
            case "==" -> "beq";
            case "!=" -> "bne";
            case "<" -> "blt";
            case "<=" -> "ble";
            case ">" -> "bgt";
            case ">=" -> "bge";
            default -> throw new UnsupportedOperationException("RISC-V: comparacion: " + operador);
        };
    }

    private String contrario(String operador) {
        return switch (operador) {
            case "==" -> "!=";
            case "!=" -> "==";
            case "<" -> ">=";
            case "<=" -> ">";
            case ">" -> "<=";
            case ">=" -> "<";
            default -> operador;
        };
    }
}