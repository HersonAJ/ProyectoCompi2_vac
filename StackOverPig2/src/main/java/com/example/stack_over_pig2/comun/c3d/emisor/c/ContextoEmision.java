package com.example.stack_over_pig2.comun.c3d.emisor.c;

import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.MarcoPila;

import java.util.LinkedHashMap;
import java.util.Map;

// Datos que comparten todos los emisores.
public class ContextoEmision {

    private final StringBuilder salida = new StringBuilder();
    private final Map<String, String> literalesTexto = new LinkedHashMap<>();
    private final MarcoPila marco;
    private int contadorEtiquetasAux = 1;

    public ContextoEmision(MarcoPila marco) {
        this.marco = marco;
    }

    // Buffer de salida. ctx.salida().append("x = 1;\n").
    public StringBuilder salida() { return salida; }

    public Map<String, String> literalesTexto() { return literalesTexto; }

    public MarcoPila marco() { return marco; }

    // Numero unico para las etiquetas de los ciclos generados.
    public int nuevaEtiquetaAux() { return contadorEtiquetasAux++; }
}