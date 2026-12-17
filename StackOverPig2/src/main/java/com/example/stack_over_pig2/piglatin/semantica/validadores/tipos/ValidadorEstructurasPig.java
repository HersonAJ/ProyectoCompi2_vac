package com.example.stack_over_pig2.piglatin.semantica.validadores.tipos;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.AccesoAtributo;
import com.example.stack_over_pig2.comun.expr.Identificador;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.DeclaracionStructP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.DefinicionEstructura;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.SimboloVariablePig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.List;
import java.util.Optional;

/**
 * Categoria: TIPOS (estructuras importadas de .y).
 *   - Cantidad o tipo incorrecto en la inicializacion  -> validarInicializacion
 *   - Acceso a atributo en algo que no es struct, o atributo inexistente -> validarAccesoAtributo
 */
public class ValidadorEstructurasPig {

    private final TablaSimbolosPig tabla;
    private final List<ErrorSemantico> errores;
    private final ValidadorTiposPig tipos;

    public ValidadorEstructurasPig(TablaSimbolosPig tabla, List<ErrorSemantico> errores, ValidadorTiposPig tipos) {
        this.tabla = tabla;
        this.errores = errores;
        this.tipos = tipos;
    }

    /** 'esto miDir : Direccion {"Calle Real", 42}': verifica cantidad y tipo de cada valor. */
    public void validarInicializacion(DeclaracionStructP d) {
        if (d.inicializacion() == null || d.inicializacion().isEmpty()) return;

        Optional<DefinicionEstructura> defOpt = tabla.buscarEstructura(d.tipo());
        if (defOpt.isEmpty()) return;

        DefinicionEstructura def = defOpt.get();
        List<String> tiposAtributos = List.copyOf(def.atributos().values());
        List<String> nombresAtributos = List.copyOf(def.atributos().keySet());

        if (d.inicializacion().size() != tiposAtributos.size()) {
            errores.add(new ErrorSemantico(d.linea(), d.columna(),
                    "Cantidad incorrecta en inicializacion de estructura",
                    "La estructura '" + d.tipo() + "' espera " + tiposAtributos.size()
                            + " valores, se encontraron " + d.inicializacion().size()));
            return;
        }

        for (int i = 0; i < d.inicializacion().size(); i++) {
            NodoExprComun valor = d.inicializacion().get(i);
            String tipoEsperado = tiposAtributos.get(i);
            String nombreAtributo = nombresAtributos.get(i);

            ValidadorTiposPig.TipoResuelto tipoValor = tipos.tipoDeExpresion(valor);
            if (tipoValor == null) continue;

            var esperado = new ValidadorTiposPig.TipoResuelto(tipoEsperado, def.dimensionesDe(nombreAtributo));
            if (!tipos.esAsignable(esperado, tipoValor)) {
                errores.add(new ErrorSemantico(valor.linea(), valor.columna(),
                        "Tipo incompatible en inicializacion de estructura",
                        "El atributo '" + nombreAtributo + "' de '" + d.tipo()
                                + "' espera '" + tipoEsperado + "', se encontro '" + tipoValor.base() + "'"));
            }
        }
    }

    /** Verifica que el objeto sea estructura y que el atributo exista; devuelve el tipo del atributo. */
    public ValidadorTiposPig.TipoResuelto validarAccesoAtributo(AccesoAtributo acceso) {
        ValidadorTiposPig.TipoResuelto tipoObjeto = tipos.tipoDeExpresion(acceso.objeto());
        if (tipoObjeto == null) {
            tipoObjeto = resolverTipoDeEstructura(acceso.objeto());
            if (tipoObjeto == null) return null;
        }

        Optional<DefinicionEstructura> defOpt = tabla.buscarEstructura(tipoObjeto.base());
        if (defOpt.isEmpty()) {
            errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(), "Acceso invalido",
                    "No se puede acceder a '" + acceso.atributo()
                            + "' porque '" + tipoObjeto.base() + "' no es una estructura"));
            return null;
        }

        DefinicionEstructura def = defOpt.get();
        String tipoAtributo = def.atributos().get(acceso.atributo());
        if (tipoAtributo == null) {
            errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(), "Atributo no encontrado",
                    "La estructura '" + tipoObjeto.base() + "' no tiene un atributo '" + acceso.atributo() + "'"));
            return null;
        }
        return new ValidadorTiposPig.TipoResuelto(tipoAtributo, def.dimensionesDe(acceso.atributo()));
    }

    private ValidadorTiposPig.TipoResuelto resolverTipoDeEstructura(NodoExprComun expr) {
        if (expr instanceof Identificador id) {
            Optional<SimboloVariablePig> simbolo = tabla.buscarVariable(id.nombre());
            if (simbolo.isPresent() && simbolo.get().esEstructura()) {
                return new ValidadorTiposPig.TipoResuelto(simbolo.get().tipo(), 0);
            }
        }
        return null;
    }
}