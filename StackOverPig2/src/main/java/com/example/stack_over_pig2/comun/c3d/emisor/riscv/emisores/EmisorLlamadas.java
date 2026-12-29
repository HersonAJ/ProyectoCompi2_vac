package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.MarcoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

import java.util.List;
import java.util.Set;

import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.A0;
import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.T0;

// Paso de argumentos, jal y retorno.
public class EmisorLlamadas {

    private final EscritorAsm asm;
    private final AccesoOperandos acceso;
    private final FuncionC3D funcion;
    private final Set<String> funciones;

    public EmisorLlamadas(ContextoRiscV ctx, AccesoOperandos acceso, FuncionC3D funcion, Set<String> funciones) {
        this.asm = ctx.asm();
        this.acceso = acceso;
        this.funcion = funcion;
        this.funciones = funciones;
    }

    public void emitirLlamada(Llamada l) {
        if (!funciones.contains(l.funcion())) {
            throw new IllegalStateException("RISC-V: la funcion no existe: " + l.funcion());
        }
        List<Operando> args = l.argumentos();
        for (int i = 0; i < args.size(); i++) {
            if (i < MarcoRiscV.ARGUMENTOS_EN_REGISTRO) {
                acceso.cargar("a" + i, args.get(i));
            } else {
                acceso.cargar(T0, args.get(i));
                asm.instruccion("sw t0, " + (i - MarcoRiscV.ARGUMENTOS_EN_REGISTRO) * 4 + "(sp)");
            }
        }
        asm.instruccion("jal ra, " + Etiquetas.funcion(l.funcion()));
        if (l.destino() != null) acceso.guardar(A0, l.destino());
    }

    // El valor viaja en a0 y se salta al epilogo.
    public void emitirRetorno(RetornoFuncion r) {
        if (r.valor() != null) acceso.cargar(A0, r.valor());
        asm.instruccion("j " + Etiquetas.fin(funcion.nombre()));
    }
}
