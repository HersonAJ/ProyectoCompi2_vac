package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.comun.expr.Binaria;

/**
 * Saltos condicionales, cortocircuito de && y ||, y el valor booleano de una condición.
 * Los demás generadores llaman aquí en lugar de emitir SaltosCondicionales a mano.
 */
public class GeneradorCondiciones {

    private static final Literal VERDADERO = new Literal(true, TiposCanonicos.BOOLEANO);
    private static final Literal FALSO = new Literal(false, TiposCanonicos.BOOLEANO);

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresiones expresiones;

    public GeneradorCondiciones(CuerpoFuncion cuerpo, GeneradorExpresiones expresiones) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
    }

    // ---------- Saltos ----------

    /** Salta a 'etiqueta' si la condición es falsa. */
    public void saltarSiFalso(NodoExprComun condicion, int etiqueta) {
        saltarSi(condicion, etiqueta, false);
    }

    /** Salta a 'etiqueta' si la condición es verdadera. */
    public void saltarSiVerdadero(NodoExprComun condicion, int etiqueta) {
        saltarSi(condicion, etiqueta, true);
    }

    private void saltarSi(NodoExprComun condicion, int etiqueta, boolean cuandoEsVerdadero) {
        // Cortocircuito: si es un && o ||, se generan los saltos internos sin evaluar el resto
        if (condicion instanceof Binaria b && (b.operador().equals("&&") || b.operador().equals("||"))) {
            saltarLogico(b, etiqueta, cuandoEsVerdadero);
            return;
        }

        Operando valor = expresiones.generar(condicion);
        if (cuandoEsVerdadero) {
            cuerpo.emitir(new SaltoCondicional(valor, "!=", FALSO, etiqueta));
        } else {
            cuerpo.emitir(new SaltoCondicional(valor, "==", FALSO, etiqueta));
        }
    }

    /** 'a && b' salta si... se decide según 'cuandoEsVerdadero'. Cortocircuito real. */
    private void saltarLogico(Binaria b, int etiqueta, boolean cuandoEsVerdadero) {
        if (b.operador().equals("&&")) {
            if (cuandoEsVerdadero) {
                // saltar si a && b es verdadero: si a es falso, no saltar; si a es verdadero, mirar b
                int noSaltar = cuerpo.nuevaEtiqueta();
                saltarSiFalso(b.izquierda(), noSaltar);
                saltarSiVerdadero(b.derecha(), etiqueta);
                cuerpo.emitir(new Etiqueta(noSaltar));
            } else {
                // saltar si a && b es falso: si a es falso, saltar; si a es verdadero, mirar b
                saltarSiFalso(b.izquierda(), etiqueta);
                saltarSiFalso(b.derecha(), etiqueta);
            }
        } else { // "||"
            if (cuandoEsVerdadero) {
                // saltar si a || b es verdadero: si a es verdadero, saltar; si a es falso, mirar b
                saltarSiVerdadero(b.izquierda(), etiqueta);
                saltarSiVerdadero(b.derecha(), etiqueta);
            } else {
                // saltar si a || b es falso: si a es verdadero, no saltar; si a es falso, mirar b
                int noSaltar = cuerpo.nuevaEtiqueta();
                saltarSiVerdadero(b.izquierda(), noSaltar);
                saltarSiFalso(b.derecha(), etiqueta);
                cuerpo.emitir(new Etiqueta(noSaltar));
            }
        }
    }

    // ---------- Valor booleano ----------

    /** Devuelve un operando (temporal) con el valor booleano de la condición. */
    public Operando valorLogico(NodoExprComun condicion) {
        Temporal resultado = cuerpo.nuevoTemporal(TiposCanonicos.BOOLEANO);
        int fin = cuerpo.nuevaEtiqueta();

        saltarSiFalso(condicion, fin);          // si es falso, saltar a 'fin'
        cuerpo.emitir(new AsignacionVariable(resultado, VERDADERO));
        int saltoFin = cuerpo.nuevaEtiqueta();
        cuerpo.emitir(new Salto(saltoFin));

        cuerpo.emitir(new Etiqueta(fin));
        cuerpo.emitir(new AsignacionVariable(resultado, FALSO));

        cuerpo.emitir(new Etiqueta(saltoFin));
        return resultado;
    }
}