package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;

import java.util.List;

/** si/sino, mientras, hacer-mientras, para, romper y continuar. Pig, Y y Z solo mapean sus nodos a estos métodos. */
public class GeneradorControl {

    public record Rama(NodoExprComun condicion, List<NodoSentenciaComun> cuerpo) { }

    private final CuerpoFuncion cuerpo;
    private final GeneradorCondiciones condiciones;
    private GeneradorBloque bloques;

    public GeneradorControl(CuerpoFuncion cuerpo, GeneradorCondiciones condiciones) {
        this.cuerpo = cuerpo;
        this.condiciones = condiciones;
    }

    public void conectar(GeneradorBloque bloques) { this.bloques = bloques; }

    /** 'cuerpoElse' puede ser null. */
    public void condicional(NodoExprComun condicion, List<NodoSentenciaComun> cuerpoSi,
                            List<Rama> ramas, List<NodoSentenciaComun> cuerpoElse) {
        boolean hayElse = cuerpoElse != null;
        boolean necesitaFin = hayElse || !ramas.isEmpty();
        int fin = necesitaFin ? cuerpo.nuevaEtiqueta() : -1;

        rama(condicion, cuerpoSi, fin, !necesitaFin);
        int pendientes = ramas.size();
        for (Rama r : ramas) {
            pendientes--;
            rama(r.condicion(), r.cuerpo(), fin, pendientes == 0 && !hayElse);
        }
        if (hayElse) bloqueEnScope(cuerpoElse);
        if (necesitaFin) cuerpo.emitir(new Etiqueta(fin));
    }

    /** Si la condición falla salta a la siguiente rama; al terminar salta al fin (salvo la última sin else). */
    private void rama(NodoExprComun cond, List<NodoSentenciaComun> cuerpoRama, int fin, boolean ultima) {
        int siguiente = cuerpo.nuevaEtiqueta();
        condiciones.saltarSiFalso(cond, siguiente);
        bloqueEnScope(cuerpoRama);
        if (!ultima) cuerpo.emitir(new Salto(fin));
        cuerpo.emitir(new Etiqueta(siguiente));
    }

    public void mientras(NodoExprComun condicion, List<NodoSentenciaComun> cuerpoCiclo) {
        int inicio = cuerpo.nuevaEtiqueta();
        int fin = cuerpo.nuevaEtiqueta();
        cuerpo.emitir(new Etiqueta(inicio));
        condiciones.saltarSiFalso(condicion, fin);
        cuerpo.entrarCiclo(inicio, fin);
        bloqueEnScope(cuerpoCiclo);
        cuerpo.salirCiclo();
        cuerpo.emitir(new Salto(inicio));
        cuerpo.emitir(new Etiqueta(fin));
    }

    /** 'continuar' va a la condición, que se evalúa al final. */
    public void hacerMientras(List<NodoSentenciaComun> cuerpoCiclo, NodoExprComun condicion) {
        int inicio = cuerpo.nuevaEtiqueta();
        int evaluar = cuerpo.nuevaEtiqueta();
        int fin = cuerpo.nuevaEtiqueta();
        cuerpo.emitir(new Etiqueta(inicio));
        cuerpo.entrarCiclo(evaluar, fin);
        bloqueEnScope(cuerpoCiclo);
        cuerpo.salirCiclo();
        cuerpo.emitir(new Etiqueta(evaluar));
        condiciones.saltarSiVerdadero(condicion, inicio);
        cuerpo.emitir(new Etiqueta(fin));
    }

    /** 'continuar' va a la actualización. inicializacion, condicion y actualizacion pueden ser null. */
    public void para(Runnable inicializacion, NodoExprComun condicion, Runnable actualizacion,
                     List<NodoSentenciaComun> cuerpoCiclo) {
        cuerpo.nombres().entrarScope();
        if (inicializacion != null) inicializacion.run();

        int inicio = cuerpo.nuevaEtiqueta();
        int continuar = cuerpo.nuevaEtiqueta();
        int fin = cuerpo.nuevaEtiqueta();
        cuerpo.emitir(new Etiqueta(inicio));
        if (condicion != null) condiciones.saltarSiFalso(condicion, fin);
        cuerpo.entrarCiclo(continuar, fin);
        bloques.generarBloque(cuerpoCiclo);
        cuerpo.salirCiclo();
        cuerpo.emitir(new Etiqueta(continuar));
        if (actualizacion != null) actualizacion.run();
        cuerpo.emitir(new Salto(inicio));
        cuerpo.emitir(new Etiqueta(fin));
        cuerpo.nombres().salirScope();
    }

    public void romper() {
        var ciclo = cuerpo.cicloActual();
        if (ciclo == null) throw new IllegalStateException("C3D: 'romper' fuera de un ciclo o switch");
        cuerpo.emitir(new Salto(ciclo.etiquetaRomper()));
    }

    public void continuar() {
        var ciclo = cuerpo.cicloActual();
        if (ciclo == null || ciclo.etiquetaContinuar() < 0) throw new IllegalStateException("C3D: 'continuar' fuera de un ciclo");
        cuerpo.emitir(new Salto(ciclo.etiquetaContinuar()));
    }

    private void bloqueEnScope(List<NodoSentenciaComun> sentencias) {
        cuerpo.nombres().entrarScope();
        bloques.generarBloque(sentencias);
        cuerpo.nombres().salirScope();
    }
}