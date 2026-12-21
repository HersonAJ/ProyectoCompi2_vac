package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradorBloque;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;

import java.util.List;

/** si/aliter, dum, facere, per, perge e interrumpe. */
public class GeneradorControlPig {

    private final CuerpoFuncion cuerpo;
    private final GeneradorCondicionesPig condiciones;
    private final GeneradorBloque bloques;

    public GeneradorControlPig(CuerpoFuncion cuerpo, GeneradorCondicionesPig condiciones, GeneradorBloque bloques) {
        this.cuerpo = cuerpo;
        this.condiciones = condiciones;
        this.bloques = bloques;
    }

    public void condicional(CondicionalP c) {
        boolean hayElse = c.cuerpoAliter() != null;
        boolean necesitaFin = hayElse || !c.ramasAliter().isEmpty();
        int fin = necesitaFin ? cuerpo.nuevaEtiqueta() : -1;

        rama(c.condicion(), c.cuerpoSi(), fin, !necesitaFin);
        int pendientes = c.ramasAliter().size();
        for (var r : c.ramasAliter()) {
            pendientes--;
            rama(r.condicion(), r.cuerpo(), fin, pendientes == 0 && !hayElse);
        }
        if (hayElse) bloqueEnScope(c.cuerpoAliter());
        if (necesitaFin) cuerpo.emitir(new Etiqueta(fin));
    }

    /** Una rama: si la condición falla salta a la siguiente; al terminar salta al fin (salvo la última sin else). */
    private void rama(NodoExprComun cond, List<NodoSentenciaComun> cuerpoRama, int fin, boolean ultima) {
        int siguiente = cuerpo.nuevaEtiqueta();
        condiciones.saltarSiFalso(cond, siguiente);
        bloqueEnScope(cuerpoRama);
        if (!ultima) cuerpo.emitir(new Salto(fin));
        cuerpo.emitir(new Etiqueta(siguiente));
    }

    public void cicloDum(CicloDumP c) {
        int inicio = cuerpo.nuevaEtiqueta();
        int fin = cuerpo.nuevaEtiqueta();
        cuerpo.emitir(new Etiqueta(inicio));
        condiciones.saltarSiFalso(c.condicion(), fin);
        cuerpo.entrarCiclo(inicio, fin);
        bloqueEnScope(c.cuerpo());
        cuerpo.salirCiclo();
        cuerpo.emitir(new Salto(inicio));
        cuerpo.emitir(new Etiqueta(fin));
    }

    public void cicloFacere(CicloFacereP c) {
        int inicio = cuerpo.nuevaEtiqueta();
        int condicion = cuerpo.nuevaEtiqueta();
        int fin = cuerpo.nuevaEtiqueta();
        cuerpo.emitir(new Etiqueta(inicio));
        cuerpo.entrarCiclo(condicion, fin);
        bloqueEnScope(c.cuerpo());
        cuerpo.salirCiclo();
        cuerpo.emitir(new Etiqueta(condicion));
        condiciones.saltarSiVerdadero(c.condicion(), inicio);
        cuerpo.emitir(new Etiqueta(fin));
    }

    public void cicloPer(CicloPerP c) {
        cuerpo.nombres().entrarScope();
        if (c.inicializacion() != null) bloques.generarSentencia(c.inicializacion());

        int inicio = cuerpo.nuevaEtiqueta();
        int continuar = cuerpo.nuevaEtiqueta();
        int fin = cuerpo.nuevaEtiqueta();
        cuerpo.emitir(new Etiqueta(inicio));
        condiciones.saltarSiFalso(c.condicion(), fin);
        cuerpo.entrarCiclo(continuar, fin);
        bloques.generarBloque(c.cuerpo());
        cuerpo.salirCiclo();
        cuerpo.emitir(new Etiqueta(continuar));
        if (c.actualizacion() != null) bloques.generarSentencia(c.actualizacion());
        cuerpo.emitir(new Salto(inicio));
        cuerpo.emitir(new Etiqueta(fin));
        cuerpo.nombres().salirScope();
    }

    /** 'perge' continúa el ciclo; 'interrumpe' lo rompe. */
    public void interrupcion(InterrupcionCicloP i) {
        var ciclo = cuerpo.cicloActual();
        if (ciclo == null) throw new IllegalStateException("Pig C3D: '" + i.tipo() + "' fuera de un ciclo");
        cuerpo.emitir(new Salto("perge".equals(i.tipo()) ? ciclo.etiquetaContinuar() : ciclo.etiquetaRomper()));
    }

    private void bloqueEnScope(List<NodoSentenciaComun> sentencias) {
        cuerpo.nombres().entrarScope();
        bloques.generarBloque(sentencias);
        cuerpo.nombres().salirScope();
    }
}