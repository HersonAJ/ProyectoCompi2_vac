package com.example.stack_over_pig2.Y.service;

import com.example.stack_over_pig2.Y.ast.nodos.NodoProgramaY;
import com.example.stack_over_pig2.Y.semantica.error.ErrorPosicional;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.TablaSimbolosY;
import com.example.stack_over_pig2.Y.semantica.tabla_tipos.TablaTiposY;

import java.util.List;

/**
 * DTO que empaqueta el resultado completo de una compilación de Y?.
 */
public class ResultadoCompilacionY {

    private final boolean exitoso;
    private final NodoProgramaY.Programa programa;
    private final String codigoPreprocesado;
    private final TablaSimbolosY tablaSimbolos;
    private final TablaTiposY tablaTipos;
    private final List<ErrorPosicional> erroresLexicos;
    private final List<ErrorPosicional> erroresSintacticos;
    private final List<ErrorSemantico> erroresSemanticos;
    private final List<String> mensajesInternos;

    public ResultadoCompilacionY(boolean exitoso,
                                 NodoProgramaY.Programa programa,
                                 String codigoPreprocesado,
                                 TablaSimbolosY tablaSimbolos,
                                 TablaTiposY tablaTipos,
                                 List<ErrorPosicional> erroresLexicos,
                                 List<ErrorPosicional> erroresSintacticos,
                                 List<ErrorSemantico> erroresSemanticos,
                                 List<String> mensajesInternos) {
        this.exitoso = exitoso;
        this.programa = programa;
        this.codigoPreprocesado = codigoPreprocesado;
        this.tablaSimbolos = tablaSimbolos;
        this.tablaTipos = tablaTipos;
        this.erroresLexicos = erroresLexicos;
        this.erroresSintacticos = erroresSintacticos;
        this.erroresSemanticos = erroresSemanticos;
        this.mensajesInternos = mensajesInternos;
    }

    public boolean isExitoso() { return exitoso; }

    public NodoProgramaY.Programa getPrograma() { return programa; }

    public String getCodigoPreprocesado() { return codigoPreprocesado; }

    public TablaSimbolosY getTablaSimbolos() { return tablaSimbolos; }

    public TablaTiposY getTablaTipos() { return tablaTipos; }

    public List<ErrorPosicional> getErroresLexicos() { return erroresLexicos; }

    public List<ErrorPosicional> getErroresSintacticos() { return erroresSintacticos; }

    public List<ErrorSemantico> getErroresSemanticos() { return erroresSemanticos; }

    public List<String> getMensajesInternos() { return mensajesInternos; }

    public boolean hayErrores() {
        return !erroresLexicos.isEmpty()
                || !erroresSintacticos.isEmpty()
                || !erroresSemanticos.isEmpty()
                || !mensajesInternos.isEmpty();
    }
}