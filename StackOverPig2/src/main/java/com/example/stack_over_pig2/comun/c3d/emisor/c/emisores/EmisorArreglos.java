package com.example.stack_over_pig2.comun.c3d.emisor.c.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoArreglo;
import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.TraductorOperandos;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

import static com.example.stack_over_pig2.comun.c3d.emisor.c.Nombres.*;

// Arreglos en el heap: crear, leer y guardar elementos.
public class EmisorArreglos {

    private final ContextoEmision ctx;
    private final TraductorOperandos traductor;

    public EmisorArreglos(ContextoEmision ctx, TraductorOperandos traductor) {
        this.ctx = ctx;
        this.traductor = traductor;
    }

    // Reserva arreglo en heap. Ej: t_dir=H; heap[H]=tam; H++; destino=t_dir; H+=tam.
    public void emitirNuevoArreglo(NuevoArreglo na, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        out.append("    ").append(T_DIR).append(" = ").append(H).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append(traductor.expr(na.tamano(), f)).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        traductor.asignar(na.destino(), T_DIR, f);
        out.append("    ").append(H).append(" = ").append(H).append(" + ").append(traductor.expr(na.tamano(), f)).append(";\n");
    }

    // Carga elemento. Ej: t_idx=ind; t_dir=arr+1+t_idx; destino=heap[t_dir].
    public void emitirCargaElemento(CargaElemento ce, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        out.append("    ").append(T_IDX).append(" = ").append(traductor.expr(ce.indice(), f)).append(";\n");
        out.append("    ").append(T_DIR).append(" = ").append(traductor.expr(ce.arreglo(), f)).append(" + 1 + ").append(T_IDX).append(";\n");
        out.append("    ").append(ce.destino().texto()).append(" = ").append(HEAP).append("[(int)").append(T_DIR).append("];\n");
    }

    // Guarda elemento. Ej: t_idx=ind; t_dir=arr+1+t_idx; heap[t_dir]=val.
    public void emitirGuardaElemento(GuardaElemento ge, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        out.append("    ").append(T_IDX).append(" = ").append(traductor.expr(ge.indice(), f)).append(";\n");
        out.append("    ").append(T_DIR).append(" = ").append(traductor.expr(ge.arreglo(), f)).append(" + 1 + ").append(T_IDX).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(T_DIR).append("] = ").append(traductor.expr(ge.valor(), f)).append(";\n");
    }
}