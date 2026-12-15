package com.example.stack_over_pig2.Y.semantica;

import com.example.stack_over_pig2.Y.ast.nodos.NodoEstructura;
import com.example.stack_over_pig2.Y.ast.nodos.NodoFuncion;
import com.example.stack_over_pig2.Y.ast.nodos.NodoProgramaY;
import com.example.stack_over_pig2.Y.ast.nodos.NodoSentencia;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.TablaSimbolosY;
import com.example.stack_over_pig2.Y.semantica.tabla_tipos.TablaTiposY;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;
import com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras;
import com.example.stack_over_pig2.comun.sentencias.CicloMientras;

import java.util.ArrayList;
import java.util.List;

public class ValidadorSemantico {

    private final TablaSimbolosY tabla = new TablaSimbolosY();
    private final TablaTiposY tablaTipos = new TablaTiposY();
    private final List<ErrorSemantico> errores = new ArrayList<>();

    private final ValidadorDeclaraciones declaraciones = new ValidadorDeclaraciones(tabla, tablaTipos, errores);
    private final ValidadorAlcance alcance = new ValidadorAlcance(tabla, errores);


    public List<ErrorSemantico> analizar(NodoProgramaY.Programa programa) {
        // Fase 1: estructuras globales y firmas de funciones
        for (NodoEstructura e : programa.estructuras()) {
            declaraciones.declararEstructura((NodoEstructura.Estructura) e);
        }
        for (NodoFuncion f : programa.funciones()) {
            declaraciones.registrarFirmaFuncion((NodoFuncion.Funcion) f);
        }
        // Fase 2: cuerpo de cada funcion
        for (NodoFuncion f : programa.funciones()) {
            procesarFuncion((NodoFuncion.Funcion) f);
        }
        return errores;
    }

    private void procesarFuncion(NodoFuncion.Funcion funcion) {
        tabla.entrarScope(TablaSimboloBase.ambitoFuncion(funcion.nombre()));
        declaraciones.declararParametrosEnScope(funcion);
        procesarBloque(funcion.cuerpo());
        tabla.salirScope();
    }

    private void procesarBloque(List<NodoSentenciaComun> bloque) {
        for (NodoSentenciaComun s : bloque) procesarSentencia(s);
    }

    private void procesarSentencia(NodoSentenciaComun s) {
        switch (s.tipoNodo()) {

            case DECLARACION_VARIABLE -> {
                declaraciones.declararVariable((DeclaracionVariable) s);
            }
            case DECLARACION_ARREGLO -> {
                declaraciones.declararArreglo((DeclaracionArreglo) s);
            }
            case DECLARACION_MATRIZ ->
                    declaraciones.declararMatriz((DeclaracionMatriz) s);

            case DECLARACION_ESTRUCTURA -> {
                DeclaracionEstructura d = (DeclaracionEstructura) s;
                alcance.resolverTipoEstructura(d.tipoEstructura(), d.linea(), d.columna());
                declaraciones.declararVariableEstructura(d);
            }
            case DECLARACION_ESTRUCTURA_LOCAL -> {
                DeclaracionEstructuraLocal d = (DeclaracionEstructuraLocal) s;
                declaraciones.declararEstructura(d.estructura());
            }

            case CONDICIONAL -> procesarCondicional((Condicional) s);
            case ELEGIR -> procesarElegir((Elegir) s);
            case CICLO_PARA -> procesarCicloPara((CicloPara) s);
            case CICLO_MIENTRAS -> procesarScopeSimple("mientras", ((CicloMientras) s).cuerpo());
            case CICLO_HACER_MIENTRAS ->
                    procesarScopeSimple("hacer-mientras", ((CicloHacerMientras) s).cuerpo());
            default -> { }
        }
    }

    private void procesarScopeSimple(String etiqueta, List<NodoSentenciaComun> cuerpo) {
        tabla.entrarScope(etiqueta);
        procesarBloque(cuerpo);
        tabla.salirScope();
    }

    private void procesarCondicional(Condicional c) {
        procesarScopeSimple("si", c.cuerpoSi());
        for (RamaSino rama : c.ramasSino()) {
            procesarScopeSimple("sino", rama.cuerpo());
        }
        if (c.cuerpoContrario() != null) {
            procesarScopeSimple("contrario", c.cuerpoContrario());
        }
    }

    private void procesarElegir(Elegir e) {
        for (CasoElegir caso : e.casos()) {
            procesarScopeSimple("caso", caso.cuerpo());
        }
        if (e.siempre() != null) {
            procesarScopeSimple("siempre", e.siempre().cuerpo());
        }
    }

    private void procesarCicloPara(CicloPara c) {
        tabla.entrarScope("para");
        declaraciones.declararVariableCiclo(c.nombreVariable(), c.tipoInicializacion(), c.linea(), c.columna());
        procesarBloque(c.cuerpo());
        tabla.salirScope();
    }

    public List<ErrorSemantico> getErrores() { return errores; }
    public TablaSimbolosY getTabla() { return tabla; }
    public TablaTiposY getTablaTipos() { return tablaTipos; }
}