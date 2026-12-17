package com.example.stack_over_pig2.piglatin.semantica.validadores.tipos;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.AccesoAtributo;
import com.example.stack_over_pig2.comun.expr.Identificador;
import com.example.stack_over_pig2.comun.expr.LlamadaMetodo;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.InstanciaObjetoP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.LiteralNuloP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.DeclaracionVariableP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Categoria: TIPOS (objetos importados de .z).
 *   - Constructor o metodo incompatible con los argumentos (sobrecarga)
 *   - Llamada a metodo sobre algo que no es objeto
 *   - Atributo de objeto inexistente
 *   - 'null' sin tipo de clase, y 'novus X() : Y' con X que no es subtipo de Y
 */
public class ValidadorObjetosPig {

    private final TablaSimbolosPig tabla;
    private final List<ErrorSemantico> errores;
    private final ValidadorTiposPig tipos;

    public ValidadorObjetosPig(TablaSimbolosPig tabla, List<ErrorSemantico> errores, ValidadorTiposPig tipos) {
        this.tabla = tabla;
        this.errores = errores;
        this.tipos = tipos;
    }

    public void validarInstanciacion(InstanciaObjetoP inst) {
        Optional<DefinicionClase> claseOpt = tabla.buscarClase(inst.tipoClase());
        if (claseOpt.isEmpty()) return;
        DefinicionClase clase = claseOpt.get();

        List<ValidadorTiposPig.TipoResuelto> tiposArgs = new ArrayList<>();
        for (NodoExprComun arg : inst.argumentos()) tiposArgs.add(tipos.tipoDeExpresion(arg));

        resolverSobrecarga(clase.constructores(), tiposArgs, inst.linea(), inst.columna(),
                clase.nombre(), "Constructor");
    }

    /** 'miObjeto.getNombre()': devuelve el tipo de retorno del metodo. */
    public ValidadorTiposPig.TipoResuelto validarLlamadaMetodo(LlamadaMetodo llamada) {
        ValidadorTiposPig.TipoResuelto tipoObjeto = tipos.tipoDeExpresion(llamada.objeto());
        if (tipoObjeto == null) {
            tipoObjeto = resolverTipoDeObjeto(llamada.objeto());
            if (tipoObjeto == null) return null;
        }

        if (tabla.buscarClase(tipoObjeto.base()).isEmpty()) {
            errores.add(new ErrorSemantico(llamada.linea(), llamada.columna(), "Acceso invalido",
                    "No se puede llamar a '" + llamada.nombre()
                            + "' porque '" + tipoObjeto.base() + "' no es un objeto"));
            return null;
        }

        List<ValidadorTiposPig.TipoResuelto> tiposArgs = new ArrayList<>();
        for (NodoExprComun arg : llamada.argumentos()) tiposArgs.add(tipos.tipoDeExpresion(arg));

        // sobrecargas del metodo en la clase y en sus ancestros
        List<Firma> firmas = new ArrayList<>();
        for (String c : tabla.cadenaDe(tipoObjeto.base())) {
            Optional<DefinicionClase> defOpt = tabla.buscarClase(c);
            if (defOpt.isEmpty()) continue;
            for (Firma f : defOpt.get().metodos()) {
                if (f.nombre().equals(llamada.nombre())) firmas.add(f);
            }
        }

        Firma firma = resolverSobrecarga(firmas, tiposArgs, llamada.linea(), llamada.columna(),
                llamada.nombre(), "Metodo");
        if (firma == null) return null;
        return firma.tipoRetorno() == null ? null : new ValidadorTiposPig.TipoResuelto(firma.tipoRetorno(), 0);
    }

    /** 'miObjeto.nombre': devuelve el tipo del atributo. */
    public ValidadorTiposPig.TipoResuelto validarAccesoAtributoObjeto(AccesoAtributo acceso) {
        ValidadorTiposPig.TipoResuelto tipoObjeto = tipos.tipoDeExpresion(acceso.objeto());
        if (tipoObjeto == null) {
            tipoObjeto = resolverTipoDeObjeto(acceso.objeto());
            if (tipoObjeto == null) return null;
        }
        if (tabla.buscarClase(tipoObjeto.base()).isEmpty()) return null;

        AtributoClase atributo = null;
        for (String c : tabla.cadenaDe(tipoObjeto.base())) {
            Optional<DefinicionClase> defOpt = tabla.buscarClase(c);
            if (defOpt.isEmpty()) continue;
            AtributoClase a = defOpt.get().atributos().get(acceso.atributo());
            if (a != null) { atributo = a; break; }
        }

        if (atributo == null) {
            errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(), "Atributo no encontrado",
                    "La clase '" + tipoObjeto.base() + "' no tiene un atributo '" + acceso.atributo() + "'"));
            return null;
        }
        return new ValidadorTiposPig.TipoResuelto(atributo.tipo(), atributo.dimensiones());
    }

    /** 'null : Tipo' en una declaracion: el tipo debe ser una clase. */
    public void validarNulo(DeclaracionVariableP d) {
        if (!(d.inicializacion() instanceof LiteralNuloP)) return;
        if (d.tipo() == null) {
            errores.add(new ErrorSemantico(d.linea(), d.columna(), "Tipo requerido",
                    "null requiere un tipo explicito: 'esto x : null : Clase;'"));
            return;
        }
        if (tabla.buscarClase(d.tipo()).isEmpty()) {
            errores.add(new ErrorSemantico(d.linea(), d.columna(), "Tipo invalido",
                    "null solo puede asignarse a tipos de clase, se encontro '" + d.tipo() + "'"));
        }
    }

    // SOBRECARGA
    private Firma resolverSobrecarga(List<Firma> firmas, List<ValidadorTiposPig.TipoResuelto> tiposArgs,
                                     int linea, int columna, String nombre, String tipoElemento) {
        if (firmas.isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna, tipoElemento + " no declarado",
                    "'" + nombre + "' no existe en la clase importada"));
            return null;
        }
        if (tiposArgs.stream().anyMatch(Objects::isNull)) return null;

        for (Firma f : firmas) {
            if (coincideExacto(f, tiposArgs)) return f;
        }
        List<Firma> candidatas = new ArrayList<>();
        for (Firma f : firmas) {
            if (coincideConConversion(f, tiposArgs)) candidatas.add(f);
        }
        if (candidatas.size() == 1) return candidatas.get(0);
        if (candidatas.size() > 1) {
            errores.add(new ErrorSemantico(linea, columna, "Llamada ambigua",
                    "Mas de una sobrecarga de '" + nombre + "' coincide con estos argumentos"));
            return null;
        }
        errores.add(new ErrorSemantico(linea, columna, "Llamada invalida",
                "Ninguna sobrecarga de '" + nombre + "' coincide con estos argumentos"));
        return null;
    }

    private boolean coincideExacto(Firma f, List<ValidadorTiposPig.TipoResuelto> tiposArgs) {
        if (f.parametros().size() != tiposArgs.size()) return false;
        for (int i = 0; i < tiposArgs.size(); i++) {
            Parametro p = f.parametros().get(i);
            if (!tipos.sonTiposEquivalentes(p.tipo(), tiposArgs.get(i).base())) return false;
            if (p.dimensiones() != tiposArgs.get(i).dimensiones()) return false;
        }
        return true;
    }

    private boolean coincideConConversion(Firma f, List<ValidadorTiposPig.TipoResuelto> tiposArgs) {
        if (f.parametros().size() != tiposArgs.size()) return false;
        for (int i = 0; i < tiposArgs.size(); i++) {
            Parametro p = f.parametros().get(i);
            var destino = new ValidadorTiposPig.TipoResuelto(p.tipo(), p.dimensiones());
            if (!tipos.esAsignable(destino, tiposArgs.get(i))) return false;
        }
        return true;
    }

    private ValidadorTiposPig.TipoResuelto resolverTipoDeObjeto(NodoExprComun expr) {
        if (expr instanceof Identificador id) {
            Optional<SimboloVariablePig> simbolo = tabla.buscarVariable(id.nombre());
            if (simbolo.isPresent() && simbolo.get().esObjeto()) {
                return new ValidadorTiposPig.TipoResuelto(simbolo.get().tipo(), 0);
            }
        }
        return null;
    }
}