package com.example.stack_over_pig2.piglatin.semantica.validadores.unicidad;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.InterrupcionCicloP;
import com.example.stack_over_pig2.piglatin.semantica.validadores.flujo.ValidadorFlujoPig;

import java.util.List;

/**
 * Categoría: UNICIDAD / CÓDIGO INALCANZABLE.
 * Reporta la primera instrucción después de un 'perge' o 'interrumpe' válido.
 * Una interrupción fuera de ciclo ya genera su propio error en flujo.
 */
public class ValidadorUnicidadPig {

    private final List<ErrorSemantico> errores;
    private final ValidadorFlujoPig flujo;

    public ValidadorUnicidadPig(List<ErrorSemantico> errores, ValidadorFlujoPig flujo) {
        this.errores = errores;
        this.flujo = flujo;
    }

    public void validarCodigoInalcanzable(List<NodoSentenciaComun> bloque) {
        if (bloque == null) return;

        boolean alcanzable = true;
        for (NodoSentenciaComun s : bloque) {
            if (!alcanzable) {
                errores.add(new ErrorSemantico(s.linea(), s.columna(), "Código inalcanzable",
                        "Esta instrucción nunca se ejecutará porque está después de 'perge' o 'interrumpe'"));
                break;
            }
            if (s instanceof InterrupcionCicloP && flujo.puedeInterrumpir()) {
                alcanzable = false;
            }
        }
    }
}