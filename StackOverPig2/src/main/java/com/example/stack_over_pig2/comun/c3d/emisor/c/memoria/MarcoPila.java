package com.example.stack_over_pig2.comun.c3d.emisor.c.memoria;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.emisor.c.analisis.AnalizadorOperandos;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

import java.util.LinkedHashMap;
import java.util.Map;

// Marco de cada funcion en el stack: offsets de variables y tamano del marco.
public class MarcoPila {

    private final AnalizadorOperandos analizador;
    private final Map<String, Map<String, Integer>> offsetsLocales = new LinkedHashMap<>();

    public MarcoPila(AnalizadorOperandos analizador) {
        this.analizador = analizador;
    }

    // Calcula offsets de locales de una función.  foo(a,b) con locales x,y → a=2,b=3,x=4,y=5.
    public void calcularOffsetsLocales(FuncionC3D f) {
        Map<String, Integer> offsets = new LinkedHashMap<>();
        boolean esMain = "main".equals(f.nombre());
        int idx = esMain ? 0 : 2 + f.parametros().size();
        for (Cuarteta c : f.cuartetas()) {
            for (Variable v : analizador.variablesDe(c)) {
                if (!offsets.containsKey(v.nombre())) {
                    offsets.put(v.nombre(), idx++);
                }
            }
        }
        offsetsLocales.put(f.nombre(), offsets);
    }

    // Tamaño total del marco.  foo(a,b) con x,y → 6 celdas.
    public int tamanoMarco(FuncionC3D f) {
        boolean esMain = "main".equals(f.nombre());
        int base = esMain ? 0 : 2 + f.parametros().size();
        Map<String, Integer> offsets = offsetsLocales.getOrDefault(f.nombre(), Map.of());
        int max = base;
        for (int v : offsets.values()) if (v >= max) max = v + 1;
        return max;
    }

    // Offset de una variable o parámetro. offsetDe(a, foo) → 2; offsetDe(x, foo) → 4.
    public int offsetDe(Variable v, FuncionC3D f) {
        boolean esMain = "main".equals(f.nombre());
        if (!esMain) {
            for (int i = 0; i < f.parametros().size(); i++) {
                if (f.parametros().get(i).nombre().equals(v.nombre())) {
                    return 2 + i;
                }
            }
        }
        Map<String, Integer> offsets = offsetsLocales.getOrDefault(f.nombre(), Map.of());
        return offsets.getOrDefault(v.nombre(), 0);
    }
}