package com.example.stack_over_pig2.Y.semantica.validadores.flujo;

import com.example.stack_over_pig2.Y.ast.nodos.sentencias.Continuar;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.Romper;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;

import java.util.List;

/**
 * Categoria: FLUJO DE CONTROL.
 *   - 'romper' fuera de ciclo o 'elegir'  -> validarRomper
 *   - 'continuar' fuera de ciclo          -> validarContinuar
 *   - Retorno no garantizado              -> validarRetornoGarantizado
 */
public class ValidadorFlujo {

    private final List<ErrorSemantico> errores;
    private int nivelCiclo = 0;
    private int nivelSwitch = 0;

    public ValidadorFlujo(List<ErrorSemantico> errores) {
        this.errores = errores;
    }

    public void entrarCiclo() { nivelCiclo++; }
    public void salirCiclo() { nivelCiclo--; }
    public void entrarSwitch() { nivelSwitch++; }
    public void salirSwitch() { nivelSwitch--; }

    /** Los consulta ValidadorUnicidad para saber si un romper/continuar es valido. */
    public boolean puedeRomper() { return nivelCiclo > 0 || nivelSwitch > 0; }
    public boolean puedeContinuar() { return nivelCiclo > 0; }

    public void validarRomper(Romper r) {
        if (!puedeRomper()) {
            errores.add(new ErrorSemantico(r.linea(), r.columna(),
                    "Corrupcion de flujo",
                    "'romper' usado fuera de un ciclo o de un 'elegir'"));
        }
    }

    public void validarContinuar(Continuar c) {
        if (!puedeContinuar()) {
            errores.add(new ErrorSemantico(c.linea(), c.columna(),
                    "Corrupcion de flujo",
                    "'continuar' usado fuera de un ciclo"));
        }
    }

    /** Una funcion con tipo de retorno debe tener 'retornar' en todos los caminos. */
    public void validarRetornoGarantizado(String tipoRetorno, List<NodoSentenciaComun> cuerpo,
                                          int lineaFuncion, int columnaFuncion) {
        if (tipoRetorno == null) return;

        if (cuerpo == null || cuerpo.isEmpty()) {
            errores.add(new ErrorSemantico(lineaFuncion, columnaFuncion,
                    "Falta de retorno",
                    "La funcion declara retorno de tipo '" + tipoRetorno + "' pero no tiene instrucciones"));
            return;
        }
        if (!AnalisisRetornoY.bloqueGarantizaRetorno(cuerpo)) {
            errores.add(new ErrorSemantico(lineaFuncion, columnaFuncion,
                    "Falta de retorno",
                    "La funcion declara retorno de tipo '" + tipoRetorno
                            + "' pero no todos los caminos terminan con 'retornar'"));
        }
    }
}