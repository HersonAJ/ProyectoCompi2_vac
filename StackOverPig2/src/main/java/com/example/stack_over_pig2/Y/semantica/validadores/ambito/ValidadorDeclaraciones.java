package com.example.stack_over_pig2.Y.semantica.validadores.ambito;

import com.example.stack_over_pig2.Y.ast.nodos.*;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.DeclaracionArreglo;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.DeclaracionEstructura;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.DeclaracionMatriz;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.DeclaracionVariable;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.AtributoEstructura;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.Parametro;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.TablaSimbolosY;
import com.example.stack_over_pig2.Y.semantica.tabla_tipos.TablaTiposY;

import java.util.ArrayList;
import java.util.List;

/**
 * Declara símbolos y tipos para .y.
 * Antes de cada declaración fija la posición (línea/columna) que verá la tabla.
 */
public class ValidadorDeclaraciones {

    private final TablaSimbolosY tabla;
    private final TablaTiposY tipos;
    private final List<ErrorSemantico> errores;

    public ValidadorDeclaraciones(TablaSimbolosY tabla, TablaTiposY tipos, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.tipos = tipos;
        this.errores = errores;
    }

    /** Registra una estructura (global o local) en símbolos y en tipos. */
    public void declararEstructura(NodoEstructura.Estructura estructura) {
        List<AtributoEstructura> atributos = new ArrayList<>();
        for (NodoAtributo a : estructura.atributos()) {
            NodoAtributo.Atributo atributo = (NodoAtributo.Atributo) a;
            String tipo = atributo.tipoPrimitivo() != null ? atributo.tipoPrimitivo() : atributo.tipoEstructura();
            atributos.add(new AtributoEstructura(atributo.nombre(), tipo));
        }

        tabla.posicion(estructura.linea(), estructura.columna());
        if (!tabla.declaracionEstructura(estructura.nombre(), atributos)) {
            errores.add(new ErrorSemantico(estructura.linea(), estructura.columna(),
                    "Declaración duplicada",
                    "La estructura '" + estructura.nombre() + "' ya existe, o tiene atributos repetidos"));
            return;
        }
        // La tabla de tipos se indexa por nombre: ver nota al final sobre estructuras locales repetidas.
        tipos.declararEstructura(estructura.nombre(), tabla.getAmbitoActual());
    }

    /** Registra la firma de una función (nombre, parámetros, tipo retorno). */
    public void registrarFirmaFuncion(NodoFuncion.Funcion funcion) {
        List<Parametro> parametros = new ArrayList<>();
        for (NodoParametro p : funcion.parametros()) {
            NodoParametro.Parametro param = (NodoParametro.Parametro) p;
            String tipo = param.tipoPrimitivo() != null ? param.tipoPrimitivo() : param.tipoEstructura();

            boolean yaExiste = parametros.stream().anyMatch(x -> x.nombre().equals(param.nombre()));
            if (yaExiste) {
                errores.add(new ErrorSemantico(param.linea(), param.columna(),
                        "Declaración duplicada",
                        "El parámetro '" + param.nombre() + "' ya fue declarado en '" + funcion.nombre() + "'"));
                continue;
            }
            parametros.add(new Parametro(
                    param.nombre(), tipo, param.esArreglo(), param.esEstructura(), param.tipoEstructura()));
        }

        tabla.posicion(funcion.linea(), funcion.columna());
        if (!tabla.declararFuncion(funcion.nombre(), parametros, funcion.tipoRetorno())) {
            errores.add(new ErrorSemantico(funcion.linea(), funcion.columna(),
                    "Declaración duplicada",
                    "La función '" + funcion.nombre() + "' ya fue declarada"));
        }
    }

    /** Declara los parámetros de una función en el scope actual. */
    public void declararParametrosEnScope(NodoFuncion.Funcion funcion) {
        for (NodoParametro p : funcion.parametros()) {
            NodoParametro.Parametro param = (NodoParametro.Parametro) p;
            String tipo = param.tipoPrimitivo() != null ? param.tipoPrimitivo() : param.tipoEstructura();

            // Estructuras y arreglos se pasan por referencia.
            boolean esReferencia = param.esEstructura() || param.esArreglo();

            tabla.posicion(param.linea(), param.columna());
            tabla.declararVariable(param.nombre(), tipo, param.esArreglo(), param.esArreglo() ? 1 : 0,
                    param.esEstructura(), param.tipoEstructura(), List.of(), esReferencia);
            if (param.esArreglo()) tipos.obtenerOCrearArreglo(tipo, 1);
        }
    }

    /** Declara una variable simple. */
    public void declararVariable(DeclaracionVariable d) {
        tabla.posicion(d.linea(), d.columna());
        if (!tabla.declararVariable(d.nombre(), d.tipo())) {
            reportarDuplicada(d.linea(), d.columna(), d.nombre());
        }
    }

    /** Declara un arreglo 1D. */
    public void declararArreglo(DeclaracionArreglo d) {
        tabla.posicion(d.linea(), d.columna());
        boolean ok = tabla.declararVariable(d.nombre(), d.tipo(), true, 1, false, null, List.of(d.tamano()));
        if (!ok) reportarDuplicada(d.linea(), d.columna(), d.nombre());
        tipos.obtenerOCrearArreglo(d.tipo(), 1);
    }

    /** Declara una matriz 2D. */
    public void declararMatriz(DeclaracionMatriz d) {
        tabla.posicion(d.linea(), d.columna());
        boolean ok = tabla.declararVariable(d.nombre(), d.tipo(), true, 2, false, null,
                List.of(d.filas(), d.columnas()));
        if (!ok) reportarDuplicada(d.linea(), d.columna(), d.nombre());
        tipos.obtenerOCrearArreglo(d.tipo(), 2);
    }

    /** Declara una variable de tipo estructura. */
    public void declararVariableEstructura(DeclaracionEstructura d) {
        tabla.posicion(d.linea(), d.columna());
        boolean ok = tabla.declararVariable(d.nombre(), null, false, 0, true, d.tipoEstructura(), List.of());
        if (!ok) reportarDuplicada(d.linea(), d.columna(), d.nombre());
    }

    /** Declara la variable de un ciclo 'para'. */
    public void declararVariableCiclo(String nombre, String tipo, int linea, int columna) {
        tabla.posicion(linea, columna);
        if (!tabla.declararVariable(nombre, tipo)) {
            reportarDuplicada(linea, columna, nombre);
        }
    }

    private void reportarDuplicada(int linea, int columna, String nombre) {
        errores.add(new ErrorSemantico(linea, columna,
                "Declaración duplicada",
                "'" + nombre + "' ya fue declarado en este ámbito"));
    }
}