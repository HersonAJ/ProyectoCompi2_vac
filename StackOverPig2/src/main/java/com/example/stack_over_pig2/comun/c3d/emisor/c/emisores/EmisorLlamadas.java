package com.example.stack_over_pig2.comun.c3d.emisor.c.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaConReceptor;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaMetodo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.emisor.c.analisis.DespachoVirtual;
import com.example.stack_over_pig2.comun.c3d.emisor.c.analisis.RegistroRetornos;
import com.example.stack_over_pig2.comun.c3d.emisor.c.analisis.TemporalesVivos;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.TraductorOperandos;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.example.stack_over_pig2.comun.c3d.emisor.c.Nombres.*;

// Llamadas, retorno y regreso al punto donde se llamo.
public class EmisorLlamadas {

    private final ContextoEmision ctx;
    private final TraductorOperandos traductor;
    private final RegistroRetornos retornos;
    private final Map<String, FuncionC3D> funciones;
    private final Map<String, ClaseC3D> clases;
    private final TemporalesVivos temporalesVivos = new TemporalesVivos();

    public EmisorLlamadas(ContextoEmision ctx, TraductorOperandos traductor, RegistroRetornos retornos,
                          Map<String, FuncionC3D> funciones, Map<String, ClaseC3D> clases) {
        this.ctx = ctx;
        this.traductor = traductor;
        this.retornos = retornos;
        this.funciones = funciones;
        this.clases = clases;
    }

    public void emitirLlamada(Llamada ll, FuncionC3D f) {
        emitirProtocolo(ll, ll.funcion(), false, null, ll.argumentos(), ll.destino(), f);
    }

    public void emitirLlamadaMetodo(LlamadaMetodo lm, FuncionC3D f) {
        emitirProtocolo(lm, lm.funcion(), lm.virtual(), lm.receptor(), lm.argumentos(), lm.destino(), f);
    }

    public void emitirLlamadaConReceptor(LlamadaConReceptor lcr, FuncionC3D f) {
        emitirProtocolo(lcr, lcr.metodo(), lcr.virtual(), lcr.receptor(), lcr.argumentos(), lcr.destino(), f);
    }

    // Marco nuevo: [0] retorno, [1] id de retorno, luego receptor (si hay) y argumentos.
    private void emitirProtocolo(Cuarteta llamada, String nombre, boolean virtual, Operando receptor,
                                 List<Operando> args, Operando destino, FuncionC3D f) {
        if (funciones.get(nombre) == null) return;
        int id = retornos.idDe(llamada);
        int tamLocales = ctx.marco().tamanoMarco(f);
        StringBuilder out = ctx.salida();

        List<String> guardados = new ArrayList<>(temporalesVivos.despuesDe(f, llamada));
        for (int i = 0; i < guardados.size(); i++) {
            out.append("    ").append(T_P).append(" = ").append(P).append(" + ").append(tamLocales + i).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(T_P).append("] = ").append(guardados.get(i)).append(";\n");
        }
        int tamMarcoActual = tamLocales + guardados.size();

        int posicion = 2;
        if (receptor != null) guardarEnMarcoNuevo(tamMarcoActual, posicion++, traductor.expr(receptor, f));
        for (Operando arg : args) guardarEnMarcoNuevo(tamMarcoActual, posicion++, traductor.expr(arg, f));
        guardarEnMarcoNuevo(tamMarcoActual, 1, String.valueOf(id));

        // El numero de clase se lee antes de mover P, porque el receptor es relativo a P.
        Map<String, String> destinos = virtual && receptor != null
                ? DespachoVirtual.destinos(clases, nombre) : Map.of();
        boolean hayVariantes = destinos.values().stream().anyMatch(d -> !nombre.equals(d));
        if (hayVariantes) {
            out.append("    ").append(T_ID).append(" = ").append(HEAP).append("[(int)")
                    .append(traductor.expr(receptor, f)).append("];\n");
        }

        out.append("    ").append(P).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
        if (hayVariantes) {
            destinos.forEach((clase, funcionDestino) -> {
                if (nombre.equals(funcionDestino)) return;
                out.append("    if (").append(T_ID).append(" == ").append(DespachoVirtual.idDe(clases, clase))
                        .append(") goto ").append(funcionDestino).append(";\n");
            });
        }
        out.append("    goto ").append(nombre).append(";\n");
        out.append("  retorno_").append(id).append(":\n");
        if (destino != null) {
            out.append("    ").append(destino.texto()).append(" = ").append(STACK).append("[(int)").append(P).append("];\n");
        }
        out.append("    ").append(P).append(" = ").append(P).append(" - ").append(tamMarcoActual).append(";\n");

        for (int i = 0; i < guardados.size(); i++) {
            out.append("    ").append(T_P).append(" = ").append(P).append(" + ").append(tamLocales + i).append(";\n");
            out.append("    ").append(guardados.get(i)).append(" = ").append(STACK).append("[(int)").append(T_P).append("];\n");
        }
    }

    private void guardarEnMarcoNuevo(int tamMarcoActual, int posicion, String valor) {
        StringBuilder out = ctx.salida();
        out.append("    ").append(T_BASE).append(" = ").append(P).append(" + ").append(tamMarcoActual).append(";\n");
        out.append("    ").append(T_P).append(" = ").append(T_BASE).append(" + ").append(posicion).append(";\n");
        out.append("    ").append(STACK).append("[(int)").append(T_P).append("] = ").append(valor).append(";\n");
    }

    public void emitirRetorno(RetornoFuncion ret, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        if (ret.valor() != null) {
            out.append("    ").append(STACK).append("[(int)").append(P).append("] = ")
                    .append(traductor.expr(ret.valor(), f)).append(";\n");
        }
        out.append("    goto ").append(f.nombre()).append("_fin;\n");
    }

    public void emitirDispatchRetorno(FuncionC3D f) {
        StringBuilder out = ctx.salida();
        List<Integer> ids = retornos.idsDe(f.nombre());
        if (ids.isEmpty()) {
            out.append("    goto FIN;\n");
            return;
        }
        out.append("    ").append(T_ID).append(" = ").append(STACK).append("[(int)(").append(P).append(" + 1)];\n");
        for (int id : ids) {
            out.append("    if (").append(T_ID).append(" == ").append(id).append(") goto retorno_")
                    .append(id).append(";\n");
        }
        out.append("    goto FIN;\n");
    }
}