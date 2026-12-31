package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradorBloque;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradorControl;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradoresComunes;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.InstanciaObjetoP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.LiteralNuloP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;

import java.util.List;

/** Recorre las sentencias de Pig y reparte cada una a los generadores comunes. */
public class GeneradorSentenciasPig implements GeneradorBloque {

    private final CuerpoFuncion cuerpo;
    private final GeneradoresComunes g;

    public GeneradorSentenciasPig(CuerpoFuncion cuerpo, GeneradoresComunes g) {
        this.cuerpo = cuerpo;
        this.g = g;
        g.conectar(this);
    }

    @Override
    public void generarBloque(List<NodoSentenciaComun> sentencias) {
        for (NodoSentenciaComun s : sentencias) generarSentencia(s);
    }

    @Override
    public void generarSentencia(NodoSentenciaComun s) {
        switch (s) {
            case DeclaracionVariableP d -> g.declaraciones().variable(d.tipo(), d.nombre(), d.inicializacion());
            case DeclaracionArregloP d -> g.declaraciones().arreglo(d.tipo(), d.nombre(), d.tamano(), d.inicializacion());
            case DeclaracionStructP d -> g.declaraciones().estructura(d.tipo(), d.nombre(), d.inicializacion());
            case AsignacionP a -> g.asignaciones().asignar(a.destino(), a.valor());
            case IncrementoDecrementoP i -> g.expresiones().incremento(i.operando(), i.operador(), true);
            case CondicionalP c -> g.control().condicional(c.condicion(), c.cuerpoSi(),
                    c.ramasAliter().stream().map(r -> new GeneradorControl.Rama(r.condicion(), r.cuerpo())).toList(),
                    c.cuerpoAliter());
            case CicloDumP c -> g.control().mientras(c.condicion(), c.cuerpo());
            case CicloFacereP c -> g.control().hacerMientras(c.cuerpo(), c.condicion());
            case CicloPerP c -> g.control().para(
                    () -> { if (c.inicializacion() != null) generarSentencia(c.inicializacion()); },
                    c.condicion(),
                    () -> { if (c.actualizacion() != null) generarSentencia(c.actualizacion()); },
                    c.cuerpo());
            case InterrupcionCicloP i -> interrupcion(i);
            case LlamadaFuncionSentenciaP l -> g.expresiones().generar(l.llamada());
            case LlamadaMetodoSentenciaP l -> g.expresiones().generar(l.llamada());
            case LecturaP l -> lectura(l);
            case EscrituraP e -> escritura(e);
            default -> throw new UnsupportedOperationException(
                    "Pig C3D: sentencia aún no soportada: " + s.getClass().getSimpleName());
        }
    }

    private void declaracionVariable(DeclaracionVariableP d) {
        if (d.inicializacion() instanceof InstanciaObjetoP || d.inicializacion() instanceof LiteralNuloP) {
            throw new UnsupportedOperationException("Pig C3D: los objetos van en el paso de clases");
        }
        g.declaraciones().variable(d.tipo(), d.nombre(), d.inicializacion());
    }

    /** 'perge' continúa el ciclo; 'interrumpe' lo rompe. */
    private void interrupcion(InterrupcionCicloP i) {
        if ("perge".equals(i.tipo())) g.control().continuar();
        else g.control().romper();
    }

    private void lectura(LecturaP l) {
        if (l.variable() == null) return;
        cuerpo.emitir(new LeerConsola(g.expresiones().variable(l.variable())));
    }

    /** '>> a >> b;' escribe cada valor sin salto de línea (igual que el generador anterior). */
    /*
    private void escritura(EscrituraP e) {
        for (NodoExprComun valor : e.valores()) {
            cuerpo.emitir(new ImprimirConsola(g.expresiones().generar(valor), true));
        }
    }*/

    /** '>> a >> b;' escribe los valores seguidos y salta de línea al final. */
    private void escritura(EscrituraP e) {
        List<NodoExprComun> valores = e.valores();
        for (int i = 0; i < valores.size(); i++) {
            boolean esUltimo = i == valores.size() - 1;
            cuerpo.emitir(new ImprimirConsola(g.expresiones().generar(valores.get(i)), esUltimo));
        }
    }
}