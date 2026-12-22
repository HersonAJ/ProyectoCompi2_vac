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

//Saltos condicionales, cortocircuito de && y ||, y el valor booleano de una condición.

public class GeneradorCondiciones {

    private static final Literal VERDADERO = new Literal(true, TiposCanonicos.BOOLEANO);
    private static final Literal FALSO = new Literal(false, TiposCanonicos.BOOLEANO);

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresiones expresiones;

    public GeneradorCondiciones(CuerpoFuncion cuerpo, GeneradorExpresiones expresiones) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
    }

    //Saltos

    // Salta a 'etiqueta' si la condición es falsa.
    public void saltarSiFalso(NodoExprComun condicion, int etiqueta) {
        saltarSi(condicion, etiqueta, false);
    }

    // Salta a 'etiqueta' si la condición es verdadera
    public void saltarSiVerdadero(NodoExprComun condicion, int etiqueta) {
        saltarSi(condicion, etiqueta, true);
    }

    private void saltarSi(NodoExprComun condicion, int etiqueta, boolean cuandoEsVerdadero) {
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

    private void saltarLogico(Binaria b, int etiqueta, boolean cuandoEsVerdadero) {
        if (b.operador().equals("&&")) {
            if (cuandoEsVerdadero) {
                int noSaltar = cuerpo.nuevaEtiqueta();
                saltarSiFalso(b.izquierda(), noSaltar);
                saltarSiVerdadero(b.derecha(), etiqueta);
                cuerpo.emitir(new Etiqueta(noSaltar));
            } else {
                saltarSiFalso(b.izquierda(), etiqueta);
                saltarSiFalso(b.derecha(), etiqueta);
            }
        } else { // "||"
            if (cuandoEsVerdadero) {
                saltarSiVerdadero(b.izquierda(), etiqueta);
                saltarSiVerdadero(b.derecha(), etiqueta);
            } else {
                int noSaltar = cuerpo.nuevaEtiqueta();
                saltarSiVerdadero(b.izquierda(), noSaltar);
                saltarSiFalso(b.derecha(), etiqueta);
                cuerpo.emitir(new Etiqueta(noSaltar));
            }
        }
    }

    // Valor booleano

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