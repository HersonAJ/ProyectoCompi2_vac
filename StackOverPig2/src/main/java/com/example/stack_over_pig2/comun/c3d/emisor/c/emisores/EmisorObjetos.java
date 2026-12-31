package com.example.stack_over_pig2.comun.c3d.emisor.c.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoObjeto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.ReservaEstructura;
import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.emisor.c.analisis.DespachoVirtual;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.DisposicionObjetos;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.TraductorOperandos;
import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

import java.util.Map;

import static com.example.stack_over_pig2.comun.c3d.emisor.c.Nombres.*;

// Estructuras y objetos en el heap: reservar, leer y guardar campos.
public class EmisorObjetos {

    private final ContextoEmision ctx;
    private final TraductorOperandos traductor;
    private final DisposicionObjetos disposicion;
    private final Map<String, ClaseC3D> clases;

    public EmisorObjetos(ContextoEmision ctx, TraductorOperandos traductor,
                         DisposicionObjetos disposicion, Map<String, ClaseC3D> clases) {
        this.ctx = ctx;
        this.traductor = traductor;
        this.disposicion = disposicion;
        this.clases = clases;
    }

    // Carga campo. Ej: t_dir=obj+offset; destino=heap[t_dir].
    public void emitirCargaCampo(CargaCampo cc, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        out.append("    ").append(T_DIR).append(" = ").append(traductor.expr(cc.objeto(), f)).append(" + ").append(disposicion.offsetCampo(cc.objeto().tipo(), cc.campo())).append(";\n");
        out.append("    ").append(cc.destino().texto()).append(" = ").append(HEAP).append("[(int)").append(T_DIR).append("];\n");
    }

    // Guarda campo. Ej: t_dir=obj+offset; heap[t_dir]=val.
    public void emitirGuardaCampo(GuardaCampo gc, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        out.append("    ").append(T_DIR).append(" = ").append(traductor.expr(gc.objeto(), f)).append(" + ").append(disposicion.offsetCampo(gc.objeto().tipo(), gc.campo())).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(T_DIR).append("] = ").append(traductor.expr(gc.valor(), f)).append(";\n");
    }

    // Reserva estructura. Ej: t_dir=H; H+=tam; por cada arreglo fijo: heap[t_dir+off]=H; heap[H]=tam; H+=tam+1; destino=t_dir.
    public void emitirReservaEstructura(ReservaEstructura re, FuncionC3D f) {
        reservar(disposicion.tamanoEstructura(re.estructura()));
        crearArreglosDeCampos(re.estructura());
        traductor.asignar(re.destino(), T_DIR, f);
    }

    // Cada campo arreglo recibe su propio arreglo (largo y elementos) y guarda la direccion.
    private void crearArreglosDeCampos(String estructura) {
        StringBuilder out = ctx.salida();
        disposicion.arreglosDeEstructura(estructura).forEach((offset, tam) -> {
            out.append("    ").append(T_P).append(" = ").append(T_DIR).append(" + ").append(offset).append(";\n");
            out.append("    ").append(HEAP).append("[(int)").append(T_P).append("] = ").append(H).append(";\n");
            out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append(tam).append(";\n");
            out.append("    ").append(H).append(" = ").append(H).append(" + ").append(tam + 1).append(";\n");
        });
    }

    // Nuevo objeto. Ej: t_dir=H; H+=tamObjeto; destino=t_dir.
    public void emitirNuevoObjeto(NuevoObjeto no, FuncionC3D f) {
        ClaseC3D clase = clases.get(no.clase());
        if (clase == null) return;
        reservar(disposicion.tamanoObjeto(clase) + 1);
        ctx.salida().append("    ").append(HEAP).append("[(int)").append(T_DIR).append("] = ")
                .append(DespachoVirtual.idDe(clases, no.clase())).append(";\n");
        traductor.asignar(no.destino(), T_DIR, f);
    }

    // Guarda la direccion libre en t_dir y avanza H.
    private void reservar(int tam) {
        StringBuilder out = ctx.salida();
        out.append("    ").append(T_DIR).append(" = ").append(H).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + ").append(tam).append(";\n");
    }
}