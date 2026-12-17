package com.example.stack_over_pig2.zetariano.semantica.validadores.flujo;

import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.CondicionalZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.RetornoZ;

import java.util.List;

/** Decide si un bloque o instrucción garantiza 'return' en todos sus caminos. */
public final class AnalisisRetornoZ {

    private AnalisisRetornoZ() { }

    public static boolean bloqueGarantizaRetorno(List<NodoSentenciaComun> bloque) {
        if (bloque == null || bloque.isEmpty()) return false;
        for (NodoSentenciaComun s : bloque) {
            if (instruccionGarantizaRetorno(s)) return true;
        }
        return false;
    }

    public static boolean instruccionGarantizaRetorno(NodoSentenciaComun s) {
        if (s instanceof RetornoZ) return true;
        if (s instanceof CondicionalZ c) {
            if (c.cuerpoSino() == null) return false;
            return bloqueGarantizaRetorno(c.cuerpoSi()) && bloqueGarantizaRetorno(c.cuerpoSino());
        }
        return false;
    }
}