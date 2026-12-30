package com.example.stack_over_pig2.comun.c3d.emisor.riscv.runtime;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

import java.util.Set;

// Lectura de una linea: cadena (rt_leer_texto) o caracter (rt_leer_caracter).
public class RutinasLectura {

    private static final String TEXTO = """
            rt_leer_texto:             # a0 = linea sin espacios iniciales ni salto
              la t0, rt_heap_ptr
              lw t2, 0(t0)
            rt_lee_otra:
              mv a0, t2
              li a1, 1024
              li a7, 8
              ecall
              mv t1, t2
              mv t5, t2
              li t4, 32
              li t6, 10
            rt_lee_salta:
              lbu t3, 0(t1)
              beqz t3, rt_lee_fin      # fin de la entrada
              bgtu t3, t4, rt_lee_copia
              beq t3, t6, rt_lee_otra  # linea en blanco
              addi t1, t1, 1
              j rt_lee_salta
            rt_lee_copia:
              lbu t3, 0(t1)
              beqz t3, rt_lee_fin
              beq t3, t6, rt_lee_fin
              li t4, 13
              beq t3, t4, rt_lee_fin
              sb t3, 0(t5)
              addi t5, t5, 1
              addi t1, t1, 1
              j rt_lee_copia
            rt_lee_fin:
              sb zero, 0(t5)
              addi t5, t5, 1
              sw t5, 0(t0)
              mv a0, t2
              ret""";

    private static final String CARACTER = """
            rt_leer_caracter:          # a0 = primer caracter de la linea
              addi sp, sp, -16
              sw ra, 12(sp)
              jal ra, rt_leer_texto
              lbu t0, 0(a0)
              li t1, 192
              blt t0, t1, rt_lcar_fin
              lbu t1, 1(a0)            # UTF-8 de dos bytes
              andi t0, t0, 31
              slli t0, t0, 6
              andi t1, t1, 63
              or t0, t0, t1
            rt_lcar_fin:
              mv a0, t0
              lw ra, 12(sp)
              addi sp, sp, 16
              ret""";

    public void emitir(EscritorAsm asm, Set<String> pedidas) {
        boolean caracter = pedidas.contains("rt_leer_caracter");
        if (caracter) asm.directiva(CARACTER);
        if (caracter || pedidas.contains("rt_leer_texto")) asm.directiva(TEXTO);
    }
}