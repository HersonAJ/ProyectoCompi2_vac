package com.example.stack_over_pig2.piglatin.semantica.validadores.nombres;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.InstanciaObjetoP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.ListaLiteralP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.UnariaP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_tipos.TablaTiposPig;

import java.util.List;

/**
 * Categoria: NOMBRES.
 *   - Identificador no declarado  -> resolverNombre
 *   - Funcion no declarada        -> resolverFuncion
 *   - Clase no declarada          -> resolverClase
 *   - Tipo no declarado           -> resolverTipo
 */
public class ValidadorNombresPig {

    private final TablaSimbolosPig tabla;
    private final TablaTiposPig tablaTipos;
    private final List<ErrorSemantico> errores;

    public ValidadorNombresPig(TablaSimbolosPig tabla, TablaTiposPig tablaTipos, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.tablaTipos = tablaTipos;
        this.errores = errores;
    }

    public void resolverExpresion(NodoExprComun expr) {
        if (expr == null) return;

        switch (expr) {
            case Identificador id -> resolverNombre(id.nombre(), id.linea(), id.columna());
            case AccesoArray a -> { resolverExpresion(a.arreglo()); resolverExpresion(a.indice()); }
            case AccesoAtributo a -> resolverExpresion(a.objeto());
            case Binaria b -> { resolverExpresion(b.izquierda()); resolverExpresion(b.derecha()); }
            case IncrementoDecremento i -> resolverExpresion(i.operando());
            case LlamadaFuncion l -> {
                resolverFuncion(l.nombre(), l.linea(), l.columna());
                l.argumentos().forEach(this::resolverExpresion);
            }
            case LlamadaMetodo l -> {
                resolverExpresion(l.objeto());
                l.argumentos().forEach(this::resolverExpresion);
            }
            case InstanciaObjetoP i -> {
                resolverClase(i.tipoClase(), i.linea(), i.columna());
                i.argumentos().forEach(this::resolverExpresion);
            }
            case ListaLiteralP l -> l.elementos().forEach(this::resolverExpresion);
            case UnariaP u -> resolverExpresion(u.operando());
            default -> { }   // literales
        }
    }

    /** Error si el nombre no es variable, funcion, clase ni estructura. */
    public void resolverNombre(String nombre, int linea, int columna) {
        if (tabla.buscarVariable(nombre).isEmpty()) {
            if (tabla.buscarFuncion(nombre).isPresent()) return;
            if (tabla.buscarClase(nombre).isPresent()) return;
            if (tabla.buscarEstructura(nombre).isPresent()) return;
            errores.add(new ErrorSemantico(linea, columna, "Identificador no declarado",
                    "'" + nombre + "' no existe en el ambito actual"));
        }
    }

    public void resolverFuncion(String nombre, int linea, int columna) {
        if (tabla.buscarFuncion(nombre).isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna, "Funcion no declarada",
                    "La funcion '" + nombre + "' no existe. ¿Falta importar un archivo .y?"));
        }
    }

    public void resolverClase(String nombre, int linea, int columna) {
        if (tabla.buscarClase(nombre).isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna, "Clase no declarada",
                    "La clase '" + nombre + "' no existe. ¿Falta importar un archivo .z?"));
        }
    }

    /** Un tipo debe ser primitivo, o una estructura o clase importada (la tabla de tipos lo sabe). */
    public void resolverTipo(String tipo, int linea, int columna) {
        if (tipo == null || tablaTipos.existe(tipo)) return;
        errores.add(new ErrorSemantico(linea, columna, "Tipo no declarado",
                "'" + tipo + "' no corresponde a ningun tipo primitivo ni a una estructura/clase importada"));
    }
}