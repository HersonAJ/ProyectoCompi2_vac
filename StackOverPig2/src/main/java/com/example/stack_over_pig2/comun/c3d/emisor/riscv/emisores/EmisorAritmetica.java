package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionUnaria;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos.esDecimal;

// Operaciones y comparaciones. Las comparaciones dan 0 o 1.
public class EmisorAritmetica {

    private final EscritorAsm asm;
    private final AccesoOperandos acceso;
    private final ContextoRiscV ctx;

    public EmisorAritmetica(ContextoRiscV ctx, AccesoOperandos acceso) {
        this.asm = ctx.asm();
        this.acceso = acceso;
        this.ctx = ctx;
    }

    public void emitirBinaria(OperacionBinaria b) {
        boolean decimal = esDecimal(b.destino()) || esDecimal(b.izquierda()) || esDecimal(b.derecha());
        // %, && y || trabajan siempre sobre enteros.
        if (decimal && !"%".equals(b.operador()) && !"&&".equals(b.operador()) && !"||".equals(b.operador())) {
            binariaDecimal(b);
        } else {
            binariaEntera(b);
        }
    }

    private void binariaEntera(OperacionBinaria b) {
        acceso.cargar("t0", b.izquierda());
        acceso.cargar("t1", b.derecha());
        if ("/".equals(b.operador()) || "%".equals(b.operador())) ctx.exigir("bnez t1", "rt_err_division");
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
        acceso.guardar("t0", b.destino());
    }

    private void binariaDecimal(OperacionBinaria b) {
        acceso.cargarDecimal("ft0", b.izquierda());
        acceso.cargarDecimal("ft1", b.derecha());
        String aritmetica = switch (b.operador()) {
            case "+" -> "fadd.d";
            case "-" -> "fsub.d";
            case "*" -> "fmul.d";
            case "/" -> "fdiv.d";
            default -> null;
        };
        if (aritmetica != null) {
            asm.instruccion(aritmetica + " ft0, ft0, ft1");
            acceso.guardarDecimal("ft0", b.destino());
        } else {
            compararDecimales(asm, b.operador());
            acceso.guardar("t0", b.destino());
        }
    }

    // Compara ft0 con ft1 y deja 0 o 1 en t0.
    static void compararDecimales(EscritorAsm asm, String operador) {
        switch (operador) {
            case "==" -> asm.instruccion("feq.d t0, ft0, ft1");
            case "!=" -> { asm.instruccion("feq.d t0, ft0, ft1"); asm.instruccion("xori t0, t0, 1"); }
            case "<" -> asm.instruccion("flt.d t0, ft0, ft1");
            case "<=" -> asm.instruccion("fle.d t0, ft0, ft1");
            case ">" -> asm.instruccion("flt.d t0, ft1, ft0");
            case ">=" -> asm.instruccion("fle.d t0, ft1, ft0");
            default -> throw new UnsupportedOperationException("RISC-V: operador decimal: " + operador);
        }
    }

    public void emitirUnaria(OperacionUnaria u) {
        if ("-".equals(u.operador()) && (esDecimal(u.operando()) || esDecimal(u.destino()))) {
            acceso.cargarDecimal("ft0", u.operando());
            asm.instruccion("fneg.d ft0, ft0");
            acceso.guardarDecimal("ft0", u.destino());
            return;
        }
        acceso.cargar("t0", u.operando());
        switch (u.operador()) {
            case "-" -> asm.instruccion("neg t0, t0");
            case "!" -> asm.instruccion("seqz t0, t0");
            default -> throw new UnsupportedOperationException("RISC-V: operador unario: " + u.operador());
        }
        acceso.guardar("t0", u.destino());
    }
}