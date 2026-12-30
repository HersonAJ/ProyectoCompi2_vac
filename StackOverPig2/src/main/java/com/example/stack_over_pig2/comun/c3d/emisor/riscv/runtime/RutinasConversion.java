package com.example.stack_over_pig2.comun.c3d.emisor.riscv.runtime;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

import java.util.Map;
import java.util.Set;

// Convierten un valor en una cadena nueva del heap; la direccion vuelve en a0.
public class RutinasConversion {

    private static final Map<String, String> CODIGO = Map.of(
            "rt_entero_a_texto", """
            rt_entero_a_texto:         # a0 = entero
              la t0, rt_heap_ptr
              lw t1, 0(t0)
              mv t2, t1
              bgez a0, rt_ent_pos
              li t3, 45                # '-'
              sb t3, 0(t1)
              addi t1, t1, 1
              neg a0, a0
            rt_ent_pos:
              la t4, rt_digitos
              addi t4, t4, 15
              sb zero, 0(t4)
              li t5, 10
            rt_ent_dig:
              remu t3, a0, t5
              addi t3, t3, 48
              addi t4, t4, -1
              sb t3, 0(t4)
              divu a0, a0, t5
              bnez a0, rt_ent_dig
            rt_ent_copia:
              lbu t3, 0(t4)
              sb t3, 0(t1)
              addi t1, t1, 1
              addi t4, t4, 1
              bnez t3, rt_ent_copia
              sw t1, 0(t0)
              mv a0, t2
              ret""",
            "rt_caracter_a_texto", """
            rt_caracter_a_texto:       # a0 = codigo del caracter
              la t0, rt_heap_ptr
              lw t1, 0(t0)
              mv t2, t1
              li t3, 128
              blt a0, t3, rt_car_uno
              srli t3, a0, 6           # UTF-8 de dos bytes
              ori t3, t3, 192
              sb t3, 0(t1)
              addi t1, t1, 1
              andi a0, a0, 63
              ori a0, a0, 128
            rt_car_uno:
              sb a0, 0(t1)
              sb zero, 1(t1)
              addi t1, t1, 2
              sw t1, 0(t0)
              mv a0, t2
              ret""",
            "rt_decimal_a_texto", """
            rt_decimal_a_texto:        # fa0 = decimal, 6 cifras como en C
              la t0, rt_heap_ptr
              lw t1, 0(t0)
              mv t2, t1
              fmv.d ft0, fa0
              fcvt.d.w ft1, zero
              flt.d t3, ft0, ft1
              beqz t3, rt_dtx_pos
              li t3, 45
              sb t3, 0(t1)
              addi t1, t1, 1
              fneg.d ft0, ft0
            rt_dtx_pos:
              fcvt.w.d a0, ft0, rtz    # parte entera
              fcvt.d.w ft1, a0
              fsub.d ft0, ft0, ft1
              li t3, 1000000
              fcvt.d.w ft1, t3
              fmul.d ft0, ft0, ft1
              fcvt.w.d a1, ft0, rmm    # decimales
              blt a1, t3, rt_dtx_entero
              addi a0, a0, 1
              sub a1, a1, t3
            rt_dtx_entero:
              la t4, rt_digitos
              addi t4, t4, 15
              sb zero, 0(t4)
              li t5, 10
            rt_dtx_dig:
              remu t3, a0, t5
              addi t3, t3, 48
              addi t4, t4, -1
              sb t3, 0(t4)
              divu a0, a0, t5
              bnez a0, rt_dtx_dig
            rt_dtx_copia:
              lbu t3, 0(t4)
              beqz t3, rt_dtx_punto
              sb t3, 0(t1)
              addi t1, t1, 1
              addi t4, t4, 1
              j rt_dtx_copia
            rt_dtx_punto:
              li t3, 46                # '.'
              sb t3, 0(t1)
              addi t1, t1, 1
              li t4, 100000
            rt_dtx_cifra:
              div t3, a1, t4
              rem a1, a1, t4
              addi t3, t3, 48
              sb t3, 0(t1)
              addi t1, t1, 1
              div t4, t4, t5
              bnez t4, rt_dtx_cifra
              sb zero, 0(t1)
              addi t1, t1, 1
              sw t1, 0(t0)
              mv a0, t2
              ret""");

    public void emitir(EscritorAsm asm, Set<String> pedidas) {
        for (String nombre : pedidas) {
            if (CODIGO.containsKey(nombre)) asm.directiva(CODIGO.get(nombre));
        }
    }
}