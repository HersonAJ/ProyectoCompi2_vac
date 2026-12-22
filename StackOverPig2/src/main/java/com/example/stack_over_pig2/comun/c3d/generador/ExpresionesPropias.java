package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

// Expresiones que solo existen en un lenguaje, o que significan otra cosa en él.
public interface ExpresionesPropias {
    boolean maneja(NodoExprComun expr);

    Operando generar(NodoExprComun expr, GeneradorExpresiones base);
}