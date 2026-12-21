package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoSentenciaComun;

import java.util.List;

/** Lo que necesitan los generadores de control de flujo para generar los cuerpos de sus bloques. */
public interface GeneradorBloque {
    void generarBloque(List<NodoSentenciaComun> cuerpo);
    void generarSentencia(NodoSentenciaComun sentencia);
}