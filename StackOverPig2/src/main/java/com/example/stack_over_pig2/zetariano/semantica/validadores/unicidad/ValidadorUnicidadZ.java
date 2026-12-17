package com.example.stack_over_pig2.zetariano.semantica.validadores.unicidad;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.ContinuarZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.RetornoZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.RomperZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.flujo.AnalisisRetornoZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.flujo.ValidadorFlujoZ;

import java.util.List;

/**
 * Categoria: UNICIDAD / CODIGO INALCANZABLE.
 * Reporta la primera instruccion que nunca se ejecutara porque la anterior ya termino el camino:
 * despues de 'return', 'break' o 'continue' validos, o de un if/else donde ambas ramas retornan.
 */
public class ValidadorUnicidadZ {

    private final List<ErrorSemantico> errores;
    private final ValidadorFlujoZ flujo;

    public ValidadorUnicidadZ(List<ErrorSemantico> errores, ValidadorFlujoZ flujo) {
        this.errores = errores;
        this.flujo = flujo;
    }

    public void validarCodigoInalcanzable(List<NodoSentenciaComun> bloque) {
        if (bloque == null) return;

        String causa = null;
        for (NodoSentenciaComun s : bloque) {
            if (causa != null) {
                errores.add(new ErrorSemantico(s.linea(), s.columna(), "Codigo inalcanzable",
                        "Esta instruccion nunca se ejecutara porque " + causa));
                break;
            }
            if (s instanceof RetornoZ) {
                causa = "esta despues de 'return'";
            } else if (s instanceof RomperZ && flujo.puedeRomper()) {
                causa = "esta despues de 'break'";
            } else if (s instanceof ContinuarZ && flujo.puedeContinuar()) {
                causa = "esta despues de 'continue'";
            } else if (AnalisisRetornoZ.instruccionGarantizaRetorno(s)) {
                causa = "todos los caminos anteriores ya terminan en 'return'";
            }
        }
    }
}