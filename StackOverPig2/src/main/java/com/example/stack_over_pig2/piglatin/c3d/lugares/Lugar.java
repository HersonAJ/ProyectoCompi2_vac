package com.example.stack_over_pig2.piglatin.c3d.lugares;

import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

/** Algo que se puede leer y escribir: una variable, un elemento de arreglo o un campo. */
public interface Lugar {
    String tipo();
    /** Devuelve el valor actual (para una variable, la propia variable; para los demás, un temporal). */
    Operando cargar(CuerpoFuncion cuerpo);
    /** El valor ya viene convertido al tipo del lugar. */
    void guardar(CuerpoFuncion cuerpo, Operando valor);
}