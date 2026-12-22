package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CopiaEstructura;

import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.piglatin.c3d.lugares.Lugar;
import com.example.stack_over_pig2.piglatin.c3d.lugares.LugarVariable;

/** 'destino = valor': variable, elemento de arreglo, campo, o copia completa de una estructura. */
public class GeneradorAsignaciones {

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresiones expresiones;
    private final ResolvedorLugares lugares;
    private final ResolvedorCampos campos;

    public GeneradorAsignaciones(CuerpoFuncion cuerpo, GeneradorExpresiones expresiones,
                                 ResolvedorLugares lugares, ResolvedorCampos campos) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
        this.lugares = lugares;
        this.campos = campos;
    }

    public void asignar(NodoExprComun destinoExpr, NodoExprComun valorExpr) {
        Operando valor = expresiones.generar(valorExpr);     // primero el valor, como en el generador anterior
        Lugar destino = lugares.resolver(destinoExpr);

        if (campos.esEstructura(destino.tipo())) {
            if (!(destino instanceof LugarVariable)) {
                throw new UnsupportedOperationException("C3D: copiar una estructura a un campo no está soportado");
            }
            cuerpo.emitir(new CopiaEstructura(destino.cargar(cuerpo), valor));
            return;
        }
        destino.guardar(cuerpo, ConversorTipos.a(cuerpo, valor, destino.tipo()));
    }
}