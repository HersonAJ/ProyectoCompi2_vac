package com.example.stack_over_pig2.Y.semantica.validadores;

import com.example.stack_over_pig2.Y.ast.nodos.*;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.TablaSimbolosY;
import com.example.stack_over_pig2.Y.semantica.tabla_tipos.TablaTiposY;
import com.example.stack_over_pig2.Y.semantica.validadores.ambito.ValidadorDeclaraciones;
import com.example.stack_over_pig2.Y.semantica.validadores.flujo.ValidadorFlujo;
import com.example.stack_over_pig2.Y.semantica.validadores.nombres.ValidadorNombres;
import com.example.stack_over_pig2.Y.semantica.validadores.tipos.ValidadorAsignaciones;
import com.example.stack_over_pig2.Y.semantica.validadores.tipos.ValidadorEstructuras;
import com.example.stack_over_pig2.Y.semantica.validadores.tipos.ValidadorTipos;
import com.example.stack_over_pig2.Y.semantica.validadores.unicidad.ValidadorUnicidad;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;
import com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras;
import com.example.stack_over_pig2.comun.sentencias.CicloMientras;

import java.util.ArrayList;
import java.util.List;

/**
 * Orquesta el analisis semantico de .y.
 * Orden: 1) estructuras y firmas  2) cuerpo de cada funcion  3) sentencias.
 * Categorias: ambito, nombres, tipos, flujo y unicidad (acceso no aplica en Y).
 */
public class ValidadorSemantico {

    private final TablaSimbolosY tabla = new TablaSimbolosY();
    private final TablaTiposY tablaTipos = new TablaTiposY();
    private final List<ErrorSemantico> errores = new ArrayList<>();

    private final ValidadorDeclaraciones declaraciones = new ValidadorDeclaraciones(tabla, tablaTipos, errores);
    private final ValidadorNombres nombres = new ValidadorNombres(tabla, errores);
    private final ValidadorTipos tipos = new ValidadorTipos(tabla, errores);
    private final ValidadorEstructuras estructuras = new ValidadorEstructuras(tabla, errores, tipos);
    private final ValidadorAsignaciones asignaciones = new ValidadorAsignaciones(tabla, errores);
    private final ValidadorFlujo flujo = new ValidadorFlujo(errores);
    private final ValidadorUnicidad unicidad = new ValidadorUnicidad(errores, flujo);

    private NodoFuncion.Funcion funcionActual;

    public List<ErrorSemantico> analizar(NodoProgramaY.Programa programa) {
        for (NodoEstructura e : programa.estructuras()) {
            declaraciones.declararEstructura((NodoEstructura.Estructura) e);
        }
        for (NodoFuncion f : programa.funciones()) {
            declaraciones.registrarFirmaFuncion((NodoFuncion.Funcion) f);
        }
        for (NodoFuncion f : programa.funciones()) {
            procesarFuncion((NodoFuncion.Funcion) f);
        }
        return errores;
    }

    private void procesarFuncion(NodoFuncion.Funcion funcion) {
        funcionActual = funcion;
        tabla.entrarScope(TablaSimboloBase.ambitoFuncion(funcion.nombre()));
        declaraciones.declararParametrosEnScope(funcion);
        procesarBloque(funcion.cuerpo());
        flujo.validarRetornoGarantizado(funcion.tipoRetorno(), funcion.cuerpo(),
                funcion.linea(), funcion.columna());
        tabla.salirScope();
        funcionActual = null;
    }

    private void procesarBloque(List<NodoSentenciaComun> bloque) {
        unicidad.validarCodigoInalcanzable(bloque);
        for (NodoSentenciaComun s : bloque) procesarSentencia(s);
    }

    private void procesarSentencia(NodoSentenciaComun s) {
        switch (s.tipoNodo()) {

            case DECLARACION_VARIABLE -> {
                DeclaracionVariable d = (DeclaracionVariable) s;
                tipos.validarInicializacion(d.tipo(), d.inicializacion());
                nombres.resolverExpresion(d.inicializacion());
                tipos.validarLlamadasEnExpresion(d.inicializacion());
                declaraciones.declararVariable(d);
            }
            case DECLARACION_ARREGLO -> {
                DeclaracionArreglo d = (DeclaracionArreglo) s;
                for (NodoExprComun expr : d.inicializacion()) {
                    tipos.validarInicializacion(d.tipo(), expr);
                    nombres.resolverExpresion(expr);
                    tipos.validarLlamadasEnExpresion(expr);
                }
                declaraciones.declararArreglo(d);
            }
            case DECLARACION_MATRIZ ->
                    declaraciones.declararMatriz((DeclaracionMatriz) s);

            case DECLARACION_ESTRUCTURA -> {
                DeclaracionEstructura d = (DeclaracionEstructura) s;
                nombres.resolverTipoEstructura(d.tipoEstructura(), d.linea(), d.columna());
                for (NodoExprComun expr : d.inicializacion()) {
                    nombres.resolverExpresion(expr);
                    tipos.tipoDeExpresion(expr);
                    tipos.validarLlamadasEnExpresion(expr);
                }
                estructuras.validarInicializacionEstructura(d);
                declaraciones.declararVariableEstructura(d);
            }
            case DECLARACION_ESTRUCTURA_LOCAL ->
                    declaraciones.declararEstructura(((DeclaracionEstructuraLocal) s).estructura());

            case ASIGNACION -> {
                Asignacion a = (Asignacion) s;
                nombres.resolverExpresion(a.destino());
                nombres.resolverExpresion(a.valor());
                asignaciones.validarDestino(a);
                tipos.validarAsignacion(a.destino(), a.valor(), a.linea(), a.columna());
            }
            case INCREMENTO_DECREMENTO -> {
                IncrementoDecremento i = (IncrementoDecremento) s;
                nombres.resolverExpresion(i.destino());
                asignaciones.validarDestino(i.destino());
                tipos.validarIncrementoDecremento(i);
            }

            case CONDICIONAL -> procesarCondicional((Condicional) s);
            case ELEGIR -> procesarElegir((Elegir) s);
            case CICLO_PARA -> procesarCicloPara((CicloPara) s);
            case CICLO_MIENTRAS -> procesarCicloMientras((CicloMientras) s);
            case CICLO_HACER_MIENTRAS -> procesarCicloHacerMientras((CicloHacerMientras) s);

            case RETORNO -> {
                Retorno r = (Retorno) s;
                nombres.resolverExpresion(r.valor());
                tipos.tipoDeExpresion(r.valor());
                String tipoEsperado = funcionActual != null ? funcionActual.tipoRetorno() : null;
                tipos.validarRetorno(r, tipoEsperado);
            }
            case IMPRIMIR -> {
                NodoExprComun valor = ((Imprimir) s).expresion();
                nombres.resolverExpresion(valor);
                tipos.validarLlamadasEnExpresion(valor);
                tipos.tipoDeExpresion(valor);
            }
            case LEER -> { }

            case ROMPER -> flujo.validarRomper((Romper) s);
            case CONTINUAR -> flujo.validarContinuar((Continuar) s);

            default -> { }
        }
    }

    // ESTRUCTURAS DE CONTROL
    private void procesarScope(String etiqueta, List<NodoSentenciaComun> cuerpo) {
        tabla.entrarScope(etiqueta);
        procesarBloque(cuerpo);
        tabla.salirScope();
    }

    /** Resuelve nombres y valida que la condicion sea booleana (como hacia el orquestador anterior). */
    private void validarCondicion(NodoExprComun condicion) {
        nombres.resolverExpresion(condicion);
        tipos.tipoDeExpresion(condicion);
        tipos.validarCondicionBooleana(condicion);
        tipos.validarLlamadasEnExpresion(condicion);
    }

    private void procesarCondicional(Condicional c) {
        validarCondicion(c.condicion());
        procesarScope("si", c.cuerpoSi());

        for (var rama : c.ramasSino()) {
            validarCondicion(rama.condicion());
            procesarScope("sino", rama.cuerpo());
        }
        if (c.cuerpoContrario() != null) {
            procesarScope("contrario", c.cuerpoContrario());
        }
    }

    private void procesarElegir(Elegir e) {
        nombres.resolverExpresion(e.expresion());
        tipos.validarLlamadasEnExpresion(e.expresion());

        flujo.entrarSwitch();
        for (var caso : e.casos()) {
            nombres.resolverExpresion(caso.valor());
            tipos.validarLlamadasEnExpresion(caso.valor());
            procesarScope("caso", caso.cuerpo());
        }
        if (e.siempre() != null) {
            procesarScope("siempre", e.siempre().cuerpo());
        }
    }

    private void procesarCicloPara(CicloPara c) {
        tabla.entrarScope("para");
        declaraciones.declararVariableCiclo(c.nombreVariable(), c.tipoInicializacion(), c.linea(), c.columna());

        nombres.resolverExpresion(c.valorInicial());
        tipos.tipoDeExpresion(c.valorInicial());
        tipos.validarLlamadasEnExpresion(c.valorInicial());

        validarCondicion(c.condicion());

        flujo.entrarCiclo();
        procesarBloque(c.cuerpo());
        flujo.salirCiclo();
        tabla.salirScope();
    }

    private void procesarCicloMientras(CicloMientras c) {
        validarCondicion(c.condicion());
        tabla.entrarScope("mientras");
        flujo.entrarCiclo();
        procesarBloque(c.cuerpo());
        flujo.salirCiclo();
        tabla.salirScope();
    }

    private void procesarCicloHacerMientras(CicloHacerMientras c) {
        tabla.entrarScope("hacer-mientras");
        flujo.entrarCiclo();
        procesarBloque(c.cuerpo());
        flujo.salirCiclo();
        tabla.salirScope();

        nombres.resolverExpresion(c.condicion());
        tipos.validarCondicionBooleana(c.condicion());
        tipos.validarLlamadasEnExpresion(c.condicion());
    }

    public List<ErrorSemantico> getErrores() { return errores; }
    public TablaSimbolosY getTabla() { return tabla; }
    public TablaTiposY getTablaTipos() { return tablaTipos; }
}