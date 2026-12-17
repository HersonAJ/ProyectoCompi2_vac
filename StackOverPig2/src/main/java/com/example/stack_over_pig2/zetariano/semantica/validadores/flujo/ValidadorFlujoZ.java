package com.example.stack_over_pig2.zetariano.semantica.validadores.flujo;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.ContinuarZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.LlamadaSuperConstructorZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.RomperZ;

import java.util.List;

/**
 * Categoria: FLUJO DE CONTROL.
 *   - 'break' fuera de ciclo o switch    -> validarRomper
 *   - 'continue' fuera de ciclo          -> validarContinuar
 *   - 'super(...)' fuera de constructor  -> validarSuperEnConstructor
 *   - Metodo con retorno no garantizado  -> validarRetornoGarantizado
 */
public class ValidadorFlujoZ {

    private final List<ErrorSemantico> errores;
    private int nivelCiclo = 0;
    private int nivelSwitch = 0;

    public ValidadorFlujoZ(List<ErrorSemantico> errores) {
        this.errores = errores;
    }

    public void entrarCiclo() { nivelCiclo++; }
    public void salirCiclo() { nivelCiclo--; }
    public void entrarSwitch() { nivelSwitch++; }
    public void salirSwitch() { nivelSwitch--; }

    public boolean puedeRomper() { return nivelCiclo > 0 || nivelSwitch > 0; }
    public boolean puedeContinuar() { return nivelCiclo > 0; }

    public void validarRomper(RomperZ r) {
        if (!puedeRomper()) {
            errores.add(new ErrorSemantico(r.linea(), r.columna(), "Flujo invalido",
                    "'break' usado fuera de un ciclo o de un switch"));
        }
    }

    public void validarContinuar(ContinuarZ c) {
        if (!puedeContinuar()) {
            errores.add(new ErrorSemantico(c.linea(), c.columna(), "Flujo invalido",
                    "'continue' usado fuera de un ciclo"));
        }
    }

    public void validarSuperEnConstructor(LlamadaSuperConstructorZ sup, boolean enConstructor) {
        if (!enConstructor) {
            errores.add(new ErrorSemantico(sup.linea(), sup.columna(), "super invalido",
                    "super(...) solo puede usarse dentro de un constructor"));
        }
    }

    public void validarRetornoGarantizado(String tipoRetorno, List<NodoSentenciaComun> cuerpo,
                                          int linea, int columna) {
        if (tipoRetorno == null) return;   // void

        if (cuerpo == null || cuerpo.isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna, "Falta de retorno",
                    "El metodo declara retorno de tipo '" + tipoRetorno + "' pero no tiene instrucciones"));
            return;
        }
        if (!AnalisisRetornoZ.bloqueGarantizaRetorno(cuerpo)) {
            errores.add(new ErrorSemantico(linea, columna, "Falta de retorno",
                    "El metodo declara retorno de tipo '" + tipoRetorno
                            + "' pero no todos los caminos terminan con 'return'"));
        }
    }
}