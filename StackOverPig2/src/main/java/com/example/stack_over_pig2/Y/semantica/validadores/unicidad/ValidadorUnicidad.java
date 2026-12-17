package com.example.stack_over_pig2.Y.semantica.validadores.unicidad;

import com.example.stack_over_pig2.Y.ast.nodos.sentencias.Continuar;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.Romper;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.semantica.validadores.flujo.AnalisisRetornoY;
import com.example.stack_over_pig2.Y.semantica.validadores.flujo.ValidadorFlujo;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;

import java.util.List;

public class ValidadorUnicidad {

    private final List<ErrorSemantico> errores;
    private final ValidadorFlujo flujo;

    public ValidadorUnicidad(List<ErrorSemantico> errores, ValidadorFlujo flujo) {
        this.errores = errores;
        this.flujo = flujo;
    }

    public void validarCodigoInalcanzable(List<NodoSentenciaComun> bloque) {
        if (bloque == null) return;

        String causa = null;
        for (NodoSentenciaComun s : bloque) {
            if (causa != null) {
                errores.add(new ErrorSemantico(s.linea(), s.columna(),
                        "Codigo inalcanzable",
                        "Esta instruccion nunca se ejecutara porque " + causa));
                break;
            }

            if (s instanceof Romper && flujo.puedeRomper()) {
                causa = "esta despues de romper";
            } else if (s instanceof Continuar && flujo.puedeContinuar()) {
                causa = "esta despues de continuar";
            } else if (AnalisisRetornoY.instruccionGarantizaRetorno(s)) {
                causa = "todos los caminos anteriores ya terminana en 'retornar'";
            }
        }
    }
}
