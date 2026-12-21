package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradorBloque;
import com.example.stack_over_pig2.comun.expr.Identificador;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.List;

/** Recorre las sentencias de Pig y reparte cada una a su generador. */
public class GeneradorSentenciasPig implements GeneradorBloque {

    private final GeneradorExpresionesPig expresiones;
    private final GeneradorControlPig control;
    private final GeneradorDeclaracionesPig declaraciones;
    private final GeneradorAsignacionesPig asignaciones;
    private final CuerpoFuncion cuerpo;

    public GeneradorSentenciasPig(CuerpoFuncion cuerpo, GeneradorExpresionesPig expresiones,
                                  GeneradorCondicionesPig condiciones, ResolvedorLugares lugares,
                                  TablaSimbolosPig tabla) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
        this.control = new GeneradorControlPig(cuerpo, condiciones, this);
        this.declaraciones = new GeneradorDeclaracionesPig(cuerpo, expresiones, tabla);
        this.asignaciones = new GeneradorAsignacionesPig(cuerpo, expresiones, lugares, tabla);
    }

    @Override
    public void generarBloque(List<NodoSentenciaComun> sentencias) {
        for (NodoSentenciaComun s : sentencias) generarSentencia(s);
    }

    @Override
    public void generarSentencia(NodoSentenciaComun s) {
        switch (s) {
            case DeclaracionVariableP d -> declaraciones.variable(d);
            case DeclaracionArregloP d -> declaraciones.arreglo(d);
            case DeclaracionStructP d -> declaraciones.estructura(d);
            case AsignacionP a -> asignaciones.asignar(a);
            case IncrementoDecrementoP i -> expresiones.incremento(i.operando(), i.operador(), true);
            case CondicionalP c -> control.condicional(c);
            case CicloDumP c -> control.cicloDum(c);
            case CicloFacereP c -> control.cicloFacere(c);
            case CicloPerP c -> control.cicloPer(c);
            case InterrupcionCicloP i -> control.interrupcion(i);
            case LecturaP l -> lectura(l);
            case EscrituraP e -> escritura(e);
            default -> throw new UnsupportedOperationException(
                    "Pig C3D: sentencia aún no soportada: " + s.getClass().getSimpleName());
        }
    }

    private void lectura(LecturaP l) {
        if (l.variable() == null) return;
        cuerpo.emitir(new LeerConsola(expresiones.variable(new Identificador(l.linea(), l.columna(), l.variable()))));
    }

    /** '>> a >> b;' escribe cada valor sin salto de línea (igual que el generador anterior). */
    private void escritura(EscrituraP e) {
        for (NodoExprComun valor : e.valores()) {
            cuerpo.emitir(new ImprimirConsola(expresiones.generar(valor), false));
        }
    }
}