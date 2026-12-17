package com.example.stack_over_pig2.piglatin.semantica.validadores.flujo;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.InterrupcionCicloP;

import java.util.List;

/**
 * Categoria: FLUJO DE CONTROL.
 *   - 'perge' / 'interrumpe' fuera de un ciclo -> validarInterrupcion
 */
public class ValidadorFlujoPig {

    private final List<ErrorSemantico> errores;
    private int nivelCiclo = 0;

    public ValidadorFlujoPig(List<ErrorSemantico> errores) {
        this.errores = errores;
    }

    public void entrarCiclo() { nivelCiclo++; }
    public void salirCiclo() { nivelCiclo--; }

    /** Lo consulta ValidadorUnicidadPig. */
    public boolean puedeInterrumpir() { return nivelCiclo > 0; }

    public void validarInterrupcion(InterrupcionCicloP i) {
        if (!puedeInterrumpir()) {
            errores.add(new ErrorSemantico(i.linea(), i.columna(), "Flujo invalido",
                    "'" + i.tipo() + "' usado fuera de un ciclo"));
        }
    }
}