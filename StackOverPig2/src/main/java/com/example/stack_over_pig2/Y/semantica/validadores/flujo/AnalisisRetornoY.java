package com.example.stack_over_pig2.Y.semantica.validadores.flujo;

import com.example.stack_over_pig2.Y.ast.nodos.sentencias.Condicional;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.Retorno;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;

import java.util.List;

/** Decide si un bloque o una instruccion garantiza 'retornar' en todos sus caminos. */
public final class AnalisisRetornoY {

    private AnalisisRetornoY() { }

    public static boolean bloqueGarantizaRetorno(List<NodoSentenciaComun> bloque) {
        if (bloque == null || bloque.isEmpty()) return false;
        for (NodoSentenciaComun s : bloque) {
            if (instruccionGarantizaRetorno(s)) return true;
        }
        return false;
    }

    public static boolean instruccionGarantizaRetorno(NodoSentenciaComun s) {
        if (s instanceof Retorno) return true;

        if (s instanceof Condicional c) {
            if (c.cuerpoContrario() == null) return false;
            if (!bloqueGarantizaRetorno(c.cuerpoSi())) return false;
            for (var rama : c.ramasSino()) {
                if (!bloqueGarantizaRetorno(rama.cuerpo())) return false;
            }
            return bloqueGarantizaRetorno(c.cuerpoContrario());
        }
        return false;
    }
}