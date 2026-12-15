package com.example.stack_over_pig2.piglatin.semantica;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.InstanciaObjetoP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.DeclaracionArregloP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.DeclaracionStructP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.DeclaracionVariableP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_tipos.TablaTiposPig;

import java.util.List;

/** Declara símbolos para .pig. Antes de cada declaración fija línea/columna. */
public class ValidadorDeclaracionesPig {

    private final TablaSimbolosPig tabla;
    private final TablaTiposPig tipos;
    private final List<ErrorSemantico> errores;

    public ValidadorDeclaracionesPig(TablaSimbolosPig tabla, TablaTiposPig tipos, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.tipos = tipos;
        this.errores = errores;
    }

    /** Variable simple. */
    public void declararVariable(DeclaracionVariableP d) {
        tabla.posicion(d.linea(), d.columna());
        if (!tabla.declararVariable(d.nombre(), d.tipo(), 0, null, false, false, d.tipo(), 0)) {
            reportarDuplicada(d.linea(), d.columna(), d.nombre());
        }
    }

    /** Arreglo (detecta si el tipo es estructura o clase). */
    public void declararArreglo(DeclaracionArregloP d) {
        boolean esEstructura = tabla.buscarEstructura(d.tipo()).isPresent();
        boolean esObjeto = tabla.buscarClase(d.tipo()).isPresent();

        tabla.posicion(d.linea(), d.columna());
        if (!tabla.declararVariable(d.nombre(), d.tipo(), 1, d.tamano(), esEstructura, esObjeto, d.tipo(), 0)) {
            reportarDuplicada(d.linea(), d.columna(), d.nombre());
        }
        tipos.obtenerOCrearArreglo(d.tipo(), 1);
    }

    /** Variable de tipo estructura. */
    public void declararStruct(DeclaracionStructP d) {
        tabla.posicion(d.linea(), d.columna());
        if (!tabla.declararVariable(d.nombre(), d.tipo(), 0, null, true, false, d.tipo(), 0)) {
            reportarDuplicada(d.linea(), d.columna(), d.nombre());
        }
    }

    /** Variable de tipo objeto (creada con 'novus' o inicializada en nulo). */
    public void declararObjeto(DeclaracionVariableP d) {
        String tipo = d.tipo();
        if (tipo == null && d.inicializacion() instanceof InstanciaObjetoP inst) {
            tipo = inst.tipoClase();
        }
        tabla.posicion(d.linea(), d.columna());
        if (!tabla.declararVariable(d.nombre(), tipo, 0, null, false, true, tipo, 0)) {
            reportarDuplicada(d.linea(), d.columna(), d.nombre());
        }
    }

    private void reportarDuplicada(int linea, int columna, String nombre) {
        errores.add(new ErrorSemantico(linea, columna, "Declaracion duplicada",
                "'" + nombre + "' ya fue declarado en este ambito"));
    }
}