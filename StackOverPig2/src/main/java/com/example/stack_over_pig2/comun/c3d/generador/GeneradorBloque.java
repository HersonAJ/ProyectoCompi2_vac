package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoSentenciaComun;

import java.util.List;

public interface GeneradorBloque {
    void generarBloque(List<NodoSentenciaComun> cuerpo);
    void generarSentencia(NodoSentenciaComun sentencia);
}