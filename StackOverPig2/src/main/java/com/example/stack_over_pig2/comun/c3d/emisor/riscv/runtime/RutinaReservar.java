package com.example.stack_over_pig2.comun.c3d.emisor.riscv.runtime;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

// a0 = bytes pedidos -> a0 = direccion alineada a 8. El heap nace en ceros y no se reutiliza.
public class RutinaReservar {

    private static final String CODIGO = """
            rt_reservar:
              la t0, rt_heap_ptr
              lw t1, 0(t0)
              addi t1, t1, 7
              andi t1, t1, -8
              add a0, a0, t1
              sw a0, 0(t0)
              mv a0, t1
              ret""";

    public void emitir(EscritorAsm asm) {
        asm.directiva(CODIGO);
    }
}