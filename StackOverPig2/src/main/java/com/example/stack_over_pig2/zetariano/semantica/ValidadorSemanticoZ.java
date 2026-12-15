package com.example.stack_over_pig2.zetariano.semantica;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras;
import com.example.stack_over_pig2.comun.sentencias.CicloMientras;
import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;
import com.example.stack_over_pig2.zetariano.ast.nodos.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.DefinicionClaseExterna;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.TablaSimbolosZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_tipos.TablaTiposZ;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ValidadorSemanticoZ {

    private final TablaSimbolosZ tabla = new TablaSimbolosZ();
    private final TablaTiposZ tablaTipos = new TablaTiposZ();
    private final List<ErrorSemantico> errores = new ArrayList<>();

    private final ValidadorDeclaracionesZ declaraciones = new ValidadorDeclaracionesZ(tabla, tablaTipos, errores);

    public List<ErrorSemantico> analizar(NodoProgramaZ programa) {
        return analizar(programa, Map.of());
    }

    public List<ErrorSemantico> analizar(NodoProgramaZ programa,
                                         Map<String, DefinicionClaseExterna> externas) {
        if (externas != null) {
            for (DefinicionClaseExterna def : externas.values()) {
                tabla.registrarClaseExterna(def);
                tablaTipos.declararClaseExterna(def.nombre(), def.superclase());
            }
        }

        NodoClaseZ clase = programa.clase();

        declaraciones.declararClase(clase);
        declaraciones.declararAtributos(clase);
        declaraciones.declararConstructores(clase);
        declaraciones.declararMetodos(clase);

        for (NodoConstructor c : clase.constructores()) {
            procesarCuerpoConParametros(TablaSimboloBase.ambitoConstructor(c.nombre()),
                    c.parametros(), c.cuerpo());
        }

        for (NodoMetodo m : clase.metodos()) {
            procesarCuerpoConParametros(TablaSimboloBase.ambitoMetodo(m.nombre()),
                    m.parametros(), m.cuerpo());
        }

        return errores;
    }

    private void procesarCuerpoConParametros(String ambito, List<NodoParametroZ> parametros,
                                             List<NodoSentenciaComun> cuerpo) {
        tabla.entrarScope(ambito);
        declaraciones.declararParametrosEnScope(parametros);
        procesarBloque(cuerpo);
        tabla.salirScope();
    }

    private void procesarBloque(List<NodoSentenciaComun> bloque) {
        for (NodoSentenciaComun s : bloque) procesarSentencia(s);
    }

    private void procesarSentencia(NodoSentenciaComun s) {
        switch (s.tipoNodo()) {
            case DECLARACION_VARIABLE -> {
                declaraciones.declararVariable((DeclaracionVariableZ) s);
            }
            case CONDICIONAL -> procesarCondicional((CondicionalZ) s);
            case SWITCH -> procesarSwitch((SwitchZ) s);
            case CICLO_PARA -> procesarCicloPara((CicloParaZ) s);
            case CICLO_MIENTRAS -> procesarScopeSimple("mientras", ((CicloMientras) s).cuerpo());
            case CICLO_HACER_MIENTRAS -> procesarScopeSimple("hacer-mientras", ((CicloHacerMientras) s).cuerpo());
            default -> { }
        }
    }

    private void procesarScopeSimple(String etiqueta, List<NodoSentenciaComun> cuerpo) {
        tabla.entrarScope(etiqueta);
        procesarBloque(cuerpo);
        tabla.salirScope();
    }

    private void procesarCondicional(CondicionalZ c) {
        procesarScopeSimple("si", c.cuerpoSi());
        if (c.cuerpoSino() != null) procesarScopeSimple("sino", c.cuerpoSino());
    }

    private void procesarSwitch(SwitchZ sw) {
        for (var caso : sw.casos()) procesarScopeSimple("caso", caso.cuerpo());
        if (sw.casoDefault() != null) procesarScopeSimple("default", sw.casoDefault().cuerpo());
    }

    private void procesarCicloPara(CicloParaZ c) {
        tabla.entrarScope("para");
        if (c.inicializacion() != null) procesarSentencia(c.inicializacion());
        procesarBloque(c.cuerpo());
        tabla.salirScope();
    }

    public List<ErrorSemantico> getErrores() { return errores; }
    public TablaSimbolosZ getTabla() { return tabla; }
    public TablaTiposZ getTablaTipos() { return tablaTipos; }
}