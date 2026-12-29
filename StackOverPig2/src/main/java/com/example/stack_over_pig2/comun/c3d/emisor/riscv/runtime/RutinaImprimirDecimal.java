package com.example.stack_over_pig2.comun.c3d.emisor.riscv.runtime;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

// Imprime fa0 con signo, parte entera, punto y 6 decimales. Parte entera de hasta 32 bits.
public class RutinaImprimirDecimal {

    private static final String CODIGO = """
            rt_imprimir_decimal:
              fmv.d ft0, fa0
              fcvt.d.w ft1, zero
              flt.d t0, ft0, ft1
              beqz t0, rt_dec_pos
              li a0, 45            # '-'
              li a7, 11
              ecall
              fneg.d ft0, ft0
            rt_dec_pos:
              fcvt.w.d t1, ft0, rtz    # parte entera
              fcvt.d.w ft1, t1
              fsub.d ft0, ft0, ft1
              li t0, 1000000
              fcvt.d.w ft1, t0
              fmul.d ft0, ft0, ft1
              fcvt.w.d t2, ft0, rmm    # 6 decimales redondeados
              blt t2, t0, rt_dec_entero
              addi t1, t1, 1
              sub t2, t2, t0
            rt_dec_entero:
              mv a0, t1
              li a7, 1
              ecall
              li a0, 46            # '.'
              li a7, 11
              ecall
              li t1, 100000
            rt_dec_cifra:
              div a0, t2, t1
              rem t2, t2, t1
              addi a0, a0, 48
              li a7, 11
              ecall
              li t0, 10
              div t1, t1, t0
              bnez t1, rt_dec_cifra
              ret""";

    public void emitir(EscritorAsm asm) {
        asm.directiva(CODIGO);
    }
}