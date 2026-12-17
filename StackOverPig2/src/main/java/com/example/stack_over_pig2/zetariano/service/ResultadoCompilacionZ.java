package com.example.stack_over_pig2.zetariano.service;

import com.example.stack_over_pig2.Y.semantica.error.ErrorPosicional;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoProgramaZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.TablaSimbolosZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_tipos.TablaTiposZ;

import java.util.List;

public class ResultadoCompilacionZ {

    private final boolean exitoso;
    private final NodoProgramaZ programa;
    private final String codigoFuente;
    private final TablaSimbolosZ tablaSimbolos;
    private final TablaTiposZ tablaTipos;
    private final List<ErrorPosicional> erroresLexicos;
    private final List<ErrorPosicional> erroresSintacticos;
    private final List<ErrorSemantico> erroresSemanticos;
    private final List<String> mensajesInternos;

    public ResultadoCompilacionZ(boolean exitoso, NodoProgramaZ programa, String codigoFuente,
                                 TablaSimbolosZ tablaSimbolos, TablaTiposZ tablaTipos,
                                 List<ErrorPosicional> erroresLexicos, List<ErrorPosicional> erroresSintacticos,
                                 List<ErrorSemantico> erroresSemanticos, List<String> mensajesInternos) {
        this.exitoso = exitoso;
        this.programa = programa;
        this.codigoFuente = codigoFuente;
        this.tablaSimbolos = tablaSimbolos;
        this.tablaTipos = tablaTipos;
        this.erroresLexicos = erroresLexicos;
        this.erroresSintacticos = erroresSintacticos;
        this.erroresSemanticos = erroresSemanticos;
        this.mensajesInternos = mensajesInternos;
    }

    public boolean isExitoso() { return exitoso; }
    public NodoProgramaZ getPrograma() { return programa; }
    public String getCodigoFuente() { return codigoFuente; }
    public TablaSimbolosZ getTablaSimbolos() { return tablaSimbolos; }
    public TablaTiposZ getTablaTipos() { return tablaTipos; }
    public List<ErrorPosicional> getErroresLexicos() { return erroresLexicos; }
    public List<ErrorPosicional> getErroresSintacticos() { return erroresSintacticos; }
    public List<ErrorSemantico> getErroresSemanticos() { return erroresSemanticos; }
    public List<String> getMensajesInternos() { return mensajesInternos; }

    public boolean hayErrores() {
        return !erroresLexicos.isEmpty() || !erroresSintacticos.isEmpty()
                || !erroresSemanticos.isEmpty() || !mensajesInternos.isEmpty();
    }
}