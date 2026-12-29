package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.T0;
import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.T1;

// Etiquetas, saltos y retorno.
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
        acceso.cargar(T0, s.izquierda());
        acceso.cargar(T1, s.derecha());
        // Un salto condicional llega a unos 4 KB. En funciones grandes se invierte y se usa j.
        if (funcion.cuartetas().size() <= 100) {
            asm.instruccion(rama(s.operador()) + " t0, t1, L" + s.etiqueta());
        } else {
            String sigue = ctx.nuevaEtiqueta("sigue");
            asm.instruccion(rama(contrario(s.operador())) + " t0, t1, " + sigue);
            asm.instruccion("j L" + s.etiqueta());
            asm.etiqueta(sigue);
        }
    }

    public void emitirRetorno() { asm.instruccion("j fin_" + funcion.nombre()); }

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
