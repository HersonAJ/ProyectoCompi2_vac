package com.example.stack_over_pig2.piglatin.semantica.validadores;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.expr.LlamadaMetodo;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoProgramaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.InstanciaObjetoP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.LiteralNuloP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.piglatin.semantica.ValidadorDeclaracionesPig;
import com.example.stack_over_pig2.piglatin.semantica.ValidadorImportacionesPig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_tipos.TablaTiposPig;
import com.example.stack_over_pig2.piglatin.semantica.validadores.flujo.ValidadorFlujoPig;
import com.example.stack_over_pig2.piglatin.semantica.validadores.nombres.ValidadorNombresPig;
import com.example.stack_over_pig2.piglatin.semantica.validadores.tipos.*;
import com.example.stack_over_pig2.piglatin.semantica.validadores.unicidad.ValidadorUnicidadPig;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Orquesta el analisis semantico de PigLatin.
 * Orden: 1) importaciones  2) variables globales  3) cuerpo del MAIOR.
 * Categorias: ambito, nombres, tipos, flujo y unicidad (acceso no aplica en Pig).
 */
public class ValidadorSemanticoPig {

    private final TablaSimbolosPig tabla = new TablaSimbolosPig();
    private final TablaTiposPig tablaTipos = new TablaTiposPig();
    private final List<ErrorSemantico> errores = new ArrayList<>();
    private final Path carpetaRaiz;

    private ValidadorImportacionesPig importaciones;
    private final ValidadorDeclaracionesPig declaraciones;
    private final ValidadorNombresPig nombres;
    private final ValidadorTiposPig tipos;
    private final ValidadorAsignacionesPig asignaciones;
    private final ValidadorEstructurasPig estructuras;
    private final ValidadorObjetosPig objetos;
    private final ValidadorFlujoPig flujo;
    private final ValidadorUnicidadPig unicidad;

    public ValidadorSemanticoPig(Path carpetaRaiz) {
        this.carpetaRaiz = carpetaRaiz;
        this.declaraciones = new ValidadorDeclaracionesPig(tabla, tablaTipos, errores);
        this.nombres = new ValidadorNombresPig(tabla, tablaTipos, errores);
        this.tipos = new ValidadorTiposPig(tabla, errores);
        this.asignaciones = new ValidadorAsignacionesPig(tabla, errores);
        this.estructuras = new ValidadorEstructurasPig(tabla, errores, tipos);
        this.objetos = new ValidadorObjetosPig(tabla, errores, tipos);
        this.flujo = new ValidadorFlujoPig(errores);
        this.unicidad = new ValidadorUnicidadPig(errores, flujo);
    }

    public List<ErrorSemantico> analizar(NodoProgramaP programa) {
        // 1. Importaciones (si una falla, no se sigue)
        importaciones = new ValidadorImportacionesPig(tabla, tablaTipos, errores, carpetaRaiz);
        if (!importaciones.procesarImportaciones(programa.importaciones())) {
            return errores;
        }
        // 2. Variables globales (solo declaraciones)
        for (NodoSentenciaComun s : programa.variablesGlobales()) procesarSentenciaGlobal(s);
        // 3. Cuerpo del MAIOR
        procesarBloque(programa.cuerpoMain());
        return errores;
    }

    private void procesarSentenciaGlobal(NodoSentenciaComun s) {
        switch (s.tipoNodo()) {
            case DECLARACION_VARIABLE -> procesarDeclaracionVariable((DeclaracionVariableP) s);
            case DECLARACION_ARREGLO -> procesarDeclaracionArreglo((DeclaracionArregloP) s);
            case DECLARACION_STRUCT -> procesarDeclaracionStruct((DeclaracionStructP) s);
            default -> { }
        }
    }

    private void procesarBloque(List<NodoSentenciaComun> bloque) {
        unicidad.validarCodigoInalcanzable(bloque);
        for (NodoSentenciaComun s : bloque) procesarSentencia(s);
    }

    private void procesarSentencia(NodoSentenciaComun s) {
        switch (s.tipoNodo()) {
            case DECLARACION_VARIABLE -> procesarDeclaracionVariable((DeclaracionVariableP) s);
            case DECLARACION_ARREGLO -> procesarDeclaracionArreglo((DeclaracionArregloP) s);
            case DECLARACION_STRUCT -> procesarDeclaracionStruct((DeclaracionStructP) s);

            case ASIGNACION -> {
                AsignacionP a = (AsignacionP) s;
                nombres.resolverExpresion(a.destino());
                nombres.resolverExpresion(a.valor());
                asignaciones.validarDestino(a);
                tipos.validarAsignacion(a.destino(), a.valor());
            }
            case INCREMENTO_DECREMENTO -> {
                IncrementoDecrementoP inc = (IncrementoDecrementoP) s;
                nombres.resolverExpresion(inc.operando());
                tipos.tipoDeExpresion(inc.operando());
            }
            case CONDICIONAL -> procesarCondicional((CondicionalP) s);
            case CICLO_DUM -> procesarCicloDum((CicloDumP) s);
            case CICLO_FACERE -> procesarCicloFacere((CicloFacereP) s);
            case CICLO_PER -> procesarCicloPer((CicloPerP) s);

            case LECTURA -> {
                LecturaP l = (LecturaP) s;
                if (l.variable() != null) nombres.resolverNombre(l.variable(), l.linea(), l.columna());
            }
            case ESCRITURA -> {
                for (NodoExprComun v : ((EscrituraP) s).valores()) {
                    nombres.resolverExpresion(v);
                    tipos.tipoDeExpresion(v);
                }
            }
            case INTERRUPCION_CICLO -> flujo.validarInterrupcion((InterrupcionCicloP) s);

            case LLAMADA_FUNCION_SENTENCIA -> {
                NodoExprComun llamada = ((LlamadaFuncionSentenciaP) s).llamada();
                nombres.resolverExpresion(llamada);
                tipos.tipoDeExpresion(llamada);
            }
            case LLAMADA_METODO_SENTENCIA -> {
                NodoExprComun llamada = ((LlamadaMetodoSentenciaP) s).llamada();
                nombres.resolverExpresion(llamada);
                objetos.validarLlamadaMetodo((LlamadaMetodo) llamada);
            }
            default -> { }
        }
    }

    // DECLARACIONES (las usan las globales y el cuerpo del MAIOR)
    private void procesarDeclaracionVariable(DeclaracionVariableP d) {
        if (d.tipo() != null) nombres.resolverTipo(d.tipo(), d.linea(), d.columna());
        nombres.resolverExpresion(d.inicializacion());
        tipos.validarInicializacion(d);
        objetos.validarNulo(d);
        if (esInstanciaDeObjeto(d)) declaraciones.declararObjeto(d);
        else declaraciones.declararVariable(d);
    }

    private void procesarDeclaracionArreglo(DeclaracionArregloP d) {
        nombres.resolverTipo(d.tipo(), d.linea(), d.columna());
        for (NodoExprComun e : d.inicializacion()) nombres.resolverExpresion(e);
        tipos.validarInicializacionArreglo(d);
        declaraciones.declararArreglo(d);
    }

    private void procesarDeclaracionStruct(DeclaracionStructP d) {
        nombres.resolverTipo(d.tipo(), d.linea(), d.columna());
        for (NodoExprComun e : d.inicializacion()) nombres.resolverExpresion(e);
        estructuras.validarInicializacion(d);
        declaraciones.declararStruct(d);
    }

    // CONDICIONAL Y CICLOS
    private void procesarScope(String etiqueta, List<NodoSentenciaComun> cuerpo) {
        tabla.entrarScope(etiqueta);
        procesarBloque(cuerpo);
        tabla.salirScope();
    }

    private void validarCondicion(NodoExprComun condicion) {
        nombres.resolverExpresion(condicion);
        tipos.validarCondicionBooleana(condicion);
    }

    private void procesarCondicional(CondicionalP c) {
        validarCondicion(c.condicion());
        procesarScope("si", c.cuerpoSi());

        for (var r : c.ramasAliter()) {
            validarCondicion(r.condicion());
            procesarScope("aliter", r.cuerpo());
        }
        if (c.cuerpoAliter() != null) procesarScope("aliter-final", c.cuerpoAliter());
    }

    private void procesarCicloDum(CicloDumP c) {
        validarCondicion(c.condicion());
        tabla.entrarScope("dum");
        flujo.entrarCiclo();
        procesarBloque(c.cuerpo());
        flujo.salirCiclo();
        tabla.salirScope();
    }

    private void procesarCicloFacere(CicloFacereP c) {
        tabla.entrarScope("facere");
        flujo.entrarCiclo();
        procesarBloque(c.cuerpo());
        flujo.salirCiclo();
        tabla.salirScope();
        validarCondicion(c.condicion());
    }

    private void procesarCicloPer(CicloPerP c) {
        tabla.entrarScope("per");
        if (c.inicializacion() != null) procesarSentencia(c.inicializacion());
        validarCondicion(c.condicion());
        flujo.entrarCiclo();
        procesarBloque(c.cuerpo());
        if (c.actualizacion() != null) procesarSentencia(c.actualizacion());
        flujo.salirCiclo();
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