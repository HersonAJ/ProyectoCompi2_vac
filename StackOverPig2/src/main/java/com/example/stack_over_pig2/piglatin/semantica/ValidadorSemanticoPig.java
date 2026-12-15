package com.example.stack_over_pig2.piglatin.semantica;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.expr.*;   // ajustar si hace falta
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoProgramaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.InstanciaObjetoP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.LiteralNuloP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_tipos.TablaTiposPig;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Orquesta el analisis semantico de PigLatin.
 * Fase actual: solo poblar tablas de simbolos y de tipos.
 * Orden: 1) importaciones  2) variables globales  3) cuerpo del MAIOR.
 */
public class ValidadorSemanticoPig {

    private final TablaSimbolosPig tabla = new TablaSimbolosPig();
    private final TablaTiposPig tablaTipos = new TablaTiposPig();
    private final List<ErrorSemantico> errores = new ArrayList<>();
    private final Path carpetaRaiz;

    private ValidadorImportacionesPig importaciones;
    private final ValidadorDeclaracionesPig declaraciones;

    public ValidadorSemanticoPig(Path carpetaRaiz) {
        this.carpetaRaiz = carpetaRaiz;
        this.declaraciones = new ValidadorDeclaracionesPig(tabla, tablaTipos, errores);
    }

    public List<ErrorSemantico> analizar(NodoProgramaP programa) {
        // 1. Importaciones (si una falla no se sigue)
        importaciones = new ValidadorImportacionesPig(tabla, tablaTipos, errores, carpetaRaiz);
        if (!importaciones.procesarImportaciones(programa.importaciones())) {
            return errores;
        }
        // 2. Variables globales
        for (NodoSentenciaComun s : programa.variablesGlobales()) procesarSentencia(s);
        // 3. Cuerpo del MAIOR
        procesarBloque(programa.cuerpoMain());
        return errores;
    }

    private void procesarBloque(List<NodoSentenciaComun> bloque) {
        for (NodoSentenciaComun s : bloque) procesarSentencia(s);
    }

    private void procesarSentencia(NodoSentenciaComun s) {
        switch (s.tipoNodo()) {
            case DECLARACION_VARIABLE -> {
                DeclaracionVariableP d = (DeclaracionVariableP) s;
                if (esInstanciaDeObjeto(d)) declaraciones.declararObjeto(d);
                else declaraciones.declararVariable(d);
            }
            case DECLARACION_ARREGLO -> declaraciones.declararArreglo((DeclaracionArregloP) s);
            case DECLARACION_STRUCT -> declaraciones.declararStruct((DeclaracionStructP) s);

            case CONDICIONAL -> procesarCondicional((CondicionalP) s);
            case CICLO_DUM -> procesarScopeSimple("dum", ((CicloDumP) s).cuerpo());
            case CICLO_FACERE -> procesarScopeSimple("facere", ((CicloFacereP) s).cuerpo());
            case CICLO_PER -> procesarCicloPer((CicloPerP) s);
            default -> { }
        }
    }

    private void procesarScopeSimple(String etiqueta, List<NodoSentenciaComun> cuerpo) {
        tabla.entrarScope(etiqueta);
        procesarBloque(cuerpo);
        tabla.salirScope();
    }

    private void procesarCondicional(CondicionalP c) {
        procesarScopeSimple("si", c.cuerpoSi());
        for (var r : c.ramasAliter()) procesarScopeSimple("aliter", r.cuerpo());
        if (c.cuerpoAliter() != null) procesarScopeSimple("aliter-final", c.cuerpoAliter());
    }

    private void procesarCicloPer(CicloPerP c) {
        tabla.entrarScope("per");
        if (c.inicializacion() != null) procesarSentencia(c.inicializacion());
        procesarBloque(c.cuerpo());
        tabla.salirScope();
    }

    private boolean esInstanciaDeObjeto(DeclaracionVariableP d) {
        if (d.inicializacion() instanceof InstanciaObjetoP) return true;
        if (d.inicializacion() instanceof LiteralNuloP && d.tipo() != null) {
            return tabla.buscarClase(d.tipo()).isPresent();
        }
        return false;
    }

    public List<ErrorSemantico> getErrores() { return errores; }
    public TablaSimbolosPig getTabla() { return tabla; }
    public TablaTiposPig getTablaTipos() { return tablaTipos; }
    public ValidadorImportacionesPig getImportaciones() { return importaciones; }
}