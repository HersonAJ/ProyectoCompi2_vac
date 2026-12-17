package com.example.stack_over_pig2.Y.semantica.validadores.tipos;

import com.example.stack_over_pig2.Y.ast.nodos.sentencias.DeclaracionEstructura;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.DefinicionEstructura;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.TablaSimbolosY;
import com.example.stack_over_pig2.comun.NodoExprComun;

import java.util.List;
import java.util.Optional;

/**
 * Categoria: TIPOS (inicializacion de estructuras).
 *   - Cantidad de valores incorrecta  -> validarInicializacionEstructura
 *   - Tipo de valor incompatible      -> validarInicializacionEstructura
 */
public class ValidadorEstructuras {

    private final TablaSimbolosY tabla;
    private final List<ErrorSemantico> errores;
    private final ValidadorTipos tipos;

    public ValidadorEstructuras(TablaSimbolosY tabla, List<ErrorSemantico> errores, ValidadorTipos tipos) {
        this.tabla = tabla;
        this.errores = errores;
        this.tipos = tipos;
    }

    public void validarInicializacionEstructura(DeclaracionEstructura d) {
        if (d.inicializacion() == null || d.inicializacion().isEmpty()) return;

        Optional<DefinicionEstructura> defOpt = tabla.buscarEstructura(d.tipoEstructura());
        if (defOpt.isEmpty()) return;

        DefinicionEstructura def = defOpt.get();
        List<String> tiposAtributos = List.copyOf(def.atributos().values());
        List<String> nombresAtributos = List.copyOf(def.atributos().keySet());

        if (d.inicializacion().size() != tiposAtributos.size()) {
            errores.add(new ErrorSemantico(d.linea(), d.columna(),
                    "Cantidad incorrecta en inicializacion de estructura",
                    "La estructura '" + d.tipoEstructura() + "' espera "
                            + tiposAtributos.size() + " valores, se encontraron "
                            + d.inicializacion().size()));
            return;
        }

        for (int i = 0; i < d.inicializacion().size(); i++) {
            NodoExprComun valor = d.inicializacion().get(i);
            String tipoEsperado = tiposAtributos.get(i);

            String tipoValor = tipos.tipoDeExpresion(valor);
            if (tipoValor == null) continue;

            if (!tipos.esAsignableA(tipoEsperado, tipoValor)) {
                errores.add(new ErrorSemantico(valor.linea(), valor.columna(),
                        "Tipo incompatible en inicializacion de estructura",
                        "El atributo '" + nombresAtributos.get(i) + "' de '" + d.tipoEstructura()
                                + "' espera '" + tipoEsperado + "', se encontro '" + tipoValor + "'"));
            }
        }
    }
}