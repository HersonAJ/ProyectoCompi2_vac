package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

import java.util.Optional;

/** Expresiones que solo existen en un lenguaje. Devuelve vacío si no es una de las suyas. */
public interface ExpresionesPropias {
    Optional<Operando> generar(NodoExprComun expr, GeneradorExpresiones base);
}