package com.example.stack_over_pig2.zetariano.semantica.validadores;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;
import com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras;
import com.example.stack_over_pig2.comun.sentencias.CicloMientras;
import com.example.stack_over_pig2.zetariano.ast.nodos.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.zetariano.semantica.UbicacionArchivoZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.DefinicionClaseExterna;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.TablaSimbolosZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_tipos.TablaTiposZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.acceso.ControlAccesoZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.ambito.ValidadorDeclaracionesZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.flujo.ValidadorFlujoZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.nombres.ValidadorImportacionesZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.nombres.ValidadorNombresZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.tipos.ValidadorHerenciaZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.tipos.ValidadorTiposZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.unicidad.ValidadorUnicidadZ;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Orquesta el analisis semantico de .z.
 * Orden: 1) paquete e importaciones  2) clase, atributos, constructores, metodos
 *        3) herencia  4) cuerpos.
 * Categorias: tipos, nombres, ambito, flujo, unicidad y acceso.
 */
public class ValidadorSemanticoZ {

    private final TablaSimbolosZ tabla = new TablaSimbolosZ();
    private final TablaTiposZ tablaTipos = new TablaTiposZ();
    private final List<ErrorSemantico> errores = new ArrayList<>();

    private final ControlAccesoZ acceso = new ControlAccesoZ(tabla, errores);
    private final ValidadorDeclaracionesZ declaraciones = new ValidadorDeclaracionesZ(tabla, tablaTipos, errores);
    private final ValidadorNombresZ nombres = new ValidadorNombresZ(tabla, tablaTipos, errores, acceso);
    private final ValidadorImportacionesZ importaciones = new ValidadorImportacionesZ(errores);
    private final ValidadorTiposZ tipos = new ValidadorTiposZ(tabla, errores, acceso);
    private final ValidadorHerenciaZ herencia = new ValidadorHerenciaZ(tabla, errores, tipos);
    private final ValidadorFlujoZ flujo = new ValidadorFlujoZ(errores);
    private final ValidadorUnicidadZ unicidad = new ValidadorUnicidadZ(errores, flujo);

    private String tipoRetornoActual;
    private boolean enConstructor = false;

    public List<ErrorSemantico> analizar(NodoProgramaZ programa) {
        return analizar(programa, Map.of(), null);
    }

    public List<ErrorSemantico> analizar(NodoProgramaZ programa, Map<String, DefinicionClaseExterna> externas) {
        return analizar(programa, externas, null);
    }

    /** 'ubicacion' puede ser null: entonces no se validan paquete, nombre de archivo ni imports. */
    public List<ErrorSemantico> analizar(NodoProgramaZ programa, Map<String, DefinicionClaseExterna> externas,
                                         UbicacionArchivoZ ubicacion) {
        String paquete = programa.paquete();
        if (paquete == null && ubicacion != null) paquete = ubicacion.paquetePorCarpeta();
        tabla.setPaquete(paquete);

        // Clases externas ANTES que tod: simbolos y tipos
        if (externas != null) {
            for (DefinicionClaseExterna def : externas.values()) {
                tabla.registrarClaseExterna(def);
                tablaTipos.declararClaseExterna(def.nombre(), def.superclase());
            }
        }

        NodoClaseZ clase = programa.clase();

        if (ubicacion != null) {
            importaciones.validarPaquete(programa, ubicacion);
            importaciones.validarNombreClase(clase, ubicacion);
            importaciones.validarImportaciones(programa.importaciones(), ubicacion);
        }

        declaraciones.declararClase(clase);
        declaraciones.declararAtributos(clase);
        declaraciones.declararConstructores(clase);
        declaraciones.declararMetodos(clase);
        herencia.validar(clase);
        herencia.validarConstructores(clase);

        for (NodoAtributoZ a : clase.atributos()) {
            nombres.validarTipoDeclarado(a.tipo(), a.linea(), a.columna());
        }

        for (NodoConstructor c : clase.constructores()) {
            validarTiposDeParametros(c.parametros());
            tipoRetornoActual = null;
            enConstructor = true;
            procesarCuerpoConParametros(TablaSimboloBase.ambitoConstructor(c.nombre()), c.parametros(), c.cuerpo());
            enConstructor = false;
        }

        for (NodoMetodo m : clase.metodos()) {
            validarTiposDeParametros(m.parametros());
            tipoRetornoActual = m.tipoRetorno();
            procesarCuerpoConParametros(TablaSimboloBase.ambitoMetodo(m.nombre()), m.parametros(), m.cuerpo());
            flujo.validarRetornoGarantizado(m.tipoRetorno(), m.cuerpo(), m.linea(), m.columna());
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
        unicidad.validarCodigoInalcanzable(bloque);
        for (NodoSentenciaComun s : bloque) procesarSentencia(s);
    }

    private void procesarSentencia(NodoSentenciaComun s) {
        switch (s.tipoNodo()) {
            case DECLARACION_VARIABLE -> {
                DeclaracionVariableZ d = (DeclaracionVariableZ) s;
                nombres.validarTipoDeclarado(d.tipo(), d.linea(), d.columna());
                nombres.resolverExpresion(d.inicializacion());
                tipos.validarInicializacion(d.tipo(), d.dimensiones(), d.inicializacion());
                declaraciones.declararVariable(d);
            }
            case ASIGNACION -> {
                AsignacionZ a = (AsignacionZ) s;
                nombres.resolverExpresion(a.destino());
                nombres.resolverExpresion(a.valor());
                tipos.validarAsignacion(a.operador(), a.destino(), a.valor());
            }
            case EXPRESION_COMO_SENTENCIA -> {
                NodoExprComun expr = ((ExpresionComoSentenciaZ) s).expresion();
                nombres.resolverExpresion(expr);
                tipos.tipoDeExpresion(expr);
            }

            case CONDICIONAL -> procesarCondicional((CondicionalZ) s);
            case SWITCH -> procesarSwitch((SwitchZ) s);
            case CICLO_PARA -> procesarCicloPara((CicloParaZ) s);
            case CICLO_MIENTRAS -> procesarCicloMientras((CicloMientras) s);
            case CICLO_HACER_MIENTRAS -> procesarCicloHacerMientras((CicloHacerMientras) s);

            case RETORNO -> {
                RetornoZ r = (RetornoZ) s;
                nombres.resolverExpresion(r.valor());
                tipos.validarRetorno(r, tipoRetornoActual);
            }
            case IMPRIMIR -> {
                NodoExprComun expr = ((ImprimirZ) s).expresion();
                nombres.resolverExpresion(expr);
                tipos.tipoDeExpresion(expr);
            }
            case LLAMADA_SUPER_CONSTRUCTOR -> {
                LlamadaSuperConstructorZ sup = (LlamadaSuperConstructorZ) s;
                flujo.validarSuperEnConstructor(sup, enConstructor);
                for (NodoExprComun arg : sup.argumentos()) {
                    nombres.resolverExpresion(arg);
                    tipos.tipoDeExpresion(arg);
                }
            }
            case ROMPER -> flujo.validarRomper((RomperZ) s);
            case CONTINUAR -> flujo.validarContinuar((ContinuarZ) s);

            default -> { }   // LEER, CASO_SWITCH, CASO_DEFAULT
        }
    }

    private void procesarScope(String etiqueta, List<NodoSentenciaComun> cuerpo) {
        tabla.entrarScope(etiqueta);
        procesarBloque(cuerpo);
        tabla.salirScope();
    }

    private void validarCondicion(NodoExprComun condicion) {
        nombres.resolverExpresion(condicion);
        tipos.validarCondicionBooleana(condicion);
    }

    private void procesarCondicional(CondicionalZ c) {
        validarCondicion(c.condicion());
        procesarScope("si", c.cuerpoSi());
        if (c.cuerpoSino() != null) procesarScope("sino", c.cuerpoSino());
    }

    private void procesarSwitch(SwitchZ sw) {
        nombres.resolverExpresion(sw.expresion());
        tipos.tipoDeExpresion(sw.expresion());
        tipos.validarTipoSwitch(sw.expresion());
        flujo.entrarSwitch();

        for (CasoSwitchZ caso : sw.casos()) procesarScope("caso", caso.cuerpo());
        if (sw.casoDefault() != null) procesarScope("default", sw.casoDefault().cuerpo());

        flujo.salirSwitch();
    }

    private void procesarCicloPara(CicloParaZ c) {
        tabla.entrarScope("para");
        if (c.inicializacion() != null) procesarSentencia(c.inicializacion());
        validarCondicion(c.condicion());

        flujo.entrarCiclo();
        procesarBloque(c.cuerpo());
        if (c.actualizacion() != null) procesarSentencia(c.actualizacion());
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
        validarCondicion(c.condicion());
    }

    private void validarTiposDeParametros(List<NodoParametroZ> parametros) {
        for (NodoParametroZ p : parametros) nombres.validarTipoDeclarado(p.tipo(), p.linea(), p.columna());
    }

    public List<ErrorSemantico> getErrores() { return errores; }
    public TablaSimbolosZ getTabla() { return tabla; }
    public TablaTiposZ getTablaTipos() { return tablaTipos; }
}