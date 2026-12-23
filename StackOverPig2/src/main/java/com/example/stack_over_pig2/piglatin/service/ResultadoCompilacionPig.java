package com.example.stack_over_pig2.piglatin.service;

import com.example.stack_over_pig2.Y.semantica.error.ErrorPosicional;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.ErrorArchivo;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoProgramaP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_tipos.TablaTiposPig;

import java.util.List;

public class ResultadoCompilacionPig {

    private final boolean exitoso;
    private final NodoProgramaP programa;
    private final TablaSimbolosPig tablaSimbolos;
    private final TablaTiposPig tablaTipos;
    private final List<ErrorPosicional> erroresLexicos;
    private final List<ErrorPosicional> erroresSintacticos;
    private final List<ErrorSemantico> erroresSemanticos;
    private final List<String> mensajesInternos;

    private final String codigoRiscV;
    private final String salidaEjecucionRiscV;

    private final ProgramaC3D programaC3D;

    /** Código C generado a partir del ProgramaC3D. null si el análisis no fue exitoso. */
    private final String codigoC;

    private List<ErrorArchivo> erroresImportados = List.of();

    public ResultadoCompilacionPig(boolean exitoso,
                                   NodoProgramaP programa,
                                   TablaSimbolosPig tablaSimbolos,
                                   TablaTiposPig tablaTipos,
                                   List<ErrorPosicional> erroresLexicos,
                                   List<ErrorPosicional> erroresSintacticos,
                                   List<ErrorSemantico> erroresSemanticos,
                                   List<String> mensajesInternos,
                                   String codigoRiscV,
                                   String salidaEjecucionRiscV,
                                   ProgramaC3D programaC3D,
                                   String codigoC) {
        this.exitoso = exitoso;
        this.programa = programa;
        this.tablaSimbolos = tablaSimbolos;
        this.tablaTipos = tablaTipos;
        this.erroresLexicos = erroresLexicos;
        this.erroresSintacticos = erroresSintacticos;
        this.erroresSemanticos = erroresSemanticos;
        this.mensajesInternos = mensajesInternos;
        this.codigoRiscV = codigoRiscV;
        this.salidaEjecucionRiscV = salidaEjecucionRiscV;
        this.programaC3D = programaC3D;
        this.codigoC = codigoC;
    }

    public ResultadoCompilacionPig conErroresImportados(List<ErrorArchivo> errores) {
        this.erroresImportados = errores;
        return this;
    }

    public List<ErrorArchivo> getErroresImportados() { return erroresImportados; }

    public boolean isExitoso() { return exitoso; }
    public NodoProgramaP getPrograma() { return programa; }
    public TablaSimbolosPig getTablaSimbolos() { return tablaSimbolos; }
    public TablaTiposPig getTablaTipos() { return tablaTipos; }
    public List<ErrorPosicional> getErroresLexicos() { return erroresLexicos; }
    public List<ErrorPosicional> getErroresSintacticos() { return erroresSintacticos; }
    public List<ErrorSemantico> getErroresSemanticos() { return erroresSemanticos; }
    public List<String> getMensajesInternos() { return mensajesInternos; }

    public String getCodigoRiscV() { return codigoRiscV; }
    public String getSalidaEjecucionRiscV() { return salidaEjecucionRiscV; }

    public ProgramaC3D getProgramaC3D() { return programaC3D; }

    public String getCodigoC() { return codigoC; }

    public boolean hayErrores() {
        return !erroresLexicos.isEmpty()
                || !erroresSintacticos.isEmpty()
                || !erroresSemanticos.isEmpty()
                || !mensajesInternos.isEmpty()
                || !erroresImportados.isEmpty();
    }
}