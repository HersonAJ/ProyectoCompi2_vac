package com.example.stack_over_pig2.comun.c3d.emisor.riscv.runtime;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

import java.util.Map;
import java.util.Set;

// Imprimir, concatenar y comparar cadenas. Una referencia nula vale como cadena vacia.
public class RutinasTexto {

    private static final Map<String, String> CODIGO = Map.of(
            "rt_imprimir_texto", """
            rt_imprimir_texto:
              bnez a0, rt_imp_ok
              la a0, rt_vacio
            rt_imp_ok:
              li a7, 4
              ecall
              ret""",
            "rt_concatenar", """
            rt_concatenar:             # a0, a1 -> a0 = cadena nueva
              bnez a0, rt_con_a
              la a0, rt_vacio
            rt_con_a:
              bnez a1, rt_con_b
              la a1, rt_vacio
            rt_con_b:
              la t0, rt_heap_ptr
              lw t1, 0(t0)
              mv t2, t1
            rt_con_izq:
              lbu t3, 0(a0)
              beqz t3, rt_con_der
              sb t3, 0(t1)
              addi t1, t1, 1
              addi a0, a0, 1
              j rt_con_izq
            rt_con_der:
              lbu t3, 0(a1)
              sb t3, 0(t1)
              addi t1, t1, 1
              addi a1, a1, 1
              bnez t3, rt_con_der
              sw t1, 0(t0)
              mv a0, t2
              ret""",
            "rt_comparar", """
            rt_comparar:               # a0, a1 -> a0 = 1 si son iguales
              bnez a0, rt_cmp_a
              la a0, rt_vacio
            rt_cmp_a:
              bnez a1, rt_cmp_ciclo
              la a1, rt_vacio
            rt_cmp_ciclo:
              lbu t0, 0(a0)
              lbu t1, 0(a1)
              bne t0, t1, rt_cmp_no
              beqz t0, rt_cmp_si
              addi a0, a0, 1
              addi a1, a1, 1
              j rt_cmp_ciclo
            rt_cmp_si:
              li a0, 1
              ret
            rt_cmp_no:
              li a0, 0
              ret""");

    public void emitir(EscritorAsm asm, Set<String> pedidas) {
        for (String nombre : pedidas) {
            if (CODIGO.containsKey(nombre)) asm.directiva(CODIGO.get(nombre));
        }
    }
}