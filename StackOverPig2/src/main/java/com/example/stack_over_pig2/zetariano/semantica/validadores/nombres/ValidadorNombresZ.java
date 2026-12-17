package com.example.stack_over_pig2.zetariano.semantica.validadores.nombres;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.comun.semantica.TablaTiposBase;
import com.example.stack_over_pig2.zetariano.ast.nodos.expr.*;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.TablaSimbolosZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.acceso.ControlAccesoZ;

import java.util.List;

/**
 * Categoria: NOMBRES.
 *   - Identificador no declarado        -> resolverNombre
 *   - Clase no declarada en 'new'       -> resolverExpresion (InstanciaObjetoZ)
 *   - Tipo declarado no valido          -> validarTipoDeclarado
 */
public class ValidadorNombresZ {

    private final TablaSimbolosZ tabla;
    private final TablaTiposBase tablaTipos;
    private final List<ErrorSemantico> errores;
    private final ControlAccesoZ control;

    public ValidadorNombresZ(TablaSimbolosZ tabla, TablaTiposBase tablaTipos,
                             List<ErrorSemantico> errores, ControlAccesoZ control) {
        this.tabla = tabla;
        this.tablaTipos = tablaTipos;
        this.errores = errores;
        this.control = control;
    }

    public void resolverExpresion(NodoExprComun expr) {
        if (expr == null) return;

        switch (expr) {
            case Identificador id -> resolverNombre(id.nombre(), id.linea(), id.columna());
            case AccesoArray a -> { resolverExpresion(a.arreglo()); resolverExpresion(a.indice()); }
            case AccesoAtributo a -> resolverExpresion(a.objeto());
            case Binaria b -> { resolverExpresion(b.izquierda()); resolverExpresion(b.derecha()); }
            case UnariaZ u -> resolverExpresion(u.operando());
            case IncrementoDecremento i -> resolverExpresion(i.operando());
            case TernariaZ t -> {
                resolverExpresion(t.condicion());
                resolverExpresion(t.siVerdadero());
                resolverExpresion(t.siFalso());
            }
            case LlamadaFuncion l -> l.argumentos().forEach(this::resolverExpresion);
            case LlamadaMetodo l -> {
                resolverExpresion(l.objeto());
                l.argumentos().forEach(this::resolverExpresion);
            }
            case InstanciaObjetoZ i -> {
                if (!tabla.esClaseConocida(i.tipoClase())) {
                    errores.add(new ErrorSemantico(i.linea(), i.columna(), "Clase no declarada",
                            "'" + i.tipoClase() + "' no corresponde a ninguna clase conocida"));
                }
                i.argumentos().forEach(this::resolverExpresion);
            }
            case ArregloNuevoZ a -> a.dimensiones().forEach(this::resolverExpresion);   // admite null
            case ListaLiteralZ l -> l.elementos().forEach(this::resolverExpresion);
            case LlamadaMetodoSuperZ l -> l.argumentos().forEach(this::resolverExpresion);
            default -> { }   // literales y 'this'
        }
    }

    /** Reporta si el nombre no existe, o si es un atributo al que no se puede acceder. */
    public void resolverNombre(String nombre, int linea, int columna) {
        if (tabla.buscarVariable(nombre).isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna, "Identificador no declarado",
                    "'" + nombre + "' no existe en el ambito actual ni es un atributo de la clase"));
            return;
        }
        if (tabla.existeVariableLocal(nombre)) return;
        tabla.buscarAtributoEn(tabla.getNombreClase(), nombre).ifPresent(a ->
                control.verificar(a.visibilidad(), a.claseDeclarante(), nombre, "El atributo", linea, columna));
    }

    /** Un tipo debe ser primitivo, String o una clase conocida (la tabla de tipos lo sabe). */
    public void validarTipoDeclarado(String tipo, int linea, int columna) {
        if (tipo == null || tablaTipos.existe(tipo)) return;
        errores.add(new ErrorSemantico(linea, columna, "Clase no declarada",
                "'" + tipo + "' no corresponde a ningun tipo primitivo ni a una clase conocida"));
    }
}