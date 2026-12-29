package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionUnaria;

import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.T0;
import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.T1;

// Operaciones enteras y comparaciones con resultado 0 o 1.
public class EmisorAritmetica {

    private final EscritorAsm asm;
    private final AccesoOperandos acceso;

    public EmisorAritmetica(ContextoRiscV ctx, AccesoOperandos acceso) {
        this.asm = ctx.asm();
        this.acceso = acceso;
    }

    public void emitirBinaria(OperacionBinaria b) {
        acceso.cargar(T0, b.izquierda());
        acceso.cargar(T1, b.derecha());
        switch (b.operador()) {
            case "+" -> asm.instruccion("add t0, t0, t1");
            case "-" -> asm.instruccion("sub t0, t0, t1");
            case "*" -> asm.instruccion("mul t0, t0, t1");
            case "/" -> asm.instruccion("div t0, t0, t1");
            case "%" -> asm.instruccion("rem t0, t0, t1");
            case "&&" -> asm.instruccion("and t0, t0, t1");
            case "||" -> asm.instruccion("or t0, t0, t1");
            case "<" -> asm.instruccion("slt t0, t0, t1");
            case ">" -> asm.instruccion("slt t0, t1, t0");
            case "<=" -> { asm.instruccion("slt t0, t1, t0"); asm.instruccion("xori t0, t0, 1"); }
            case ">=" -> { asm.instruccion("slt t0, t0, t1"); asm.instruccion("xori t0, t0, 1"); }
            case "==" -> { asm.instruccion("xor t0, t0, t1"); asm.instruccion("seqz t0, t0"); }
            case "!=" -> { asm.instruccion("xor t0, t0, t1"); asm.instruccion("snez t0, t0"); }
            default -> throw new UnsupportedOperationException("RISC-V: operador: " + b.operador());
        }
        acceso.guardar(T0, b.destino());
    }

    public void emitirUnaria(OperacionUnaria u) {
        acceso.cargar(T0, u.operando());
        switch (u.operador()) {
            case "-" -> asm.instruccion("neg t0, t0");
            case "!" -> asm.instruccion("seqz t0, t0");
            default -> throw new UnsupportedOperationException("RISC-V: operador unario: " + u.operador());
        }
        acceso.guardar(T0, u.destino());
    }
}
