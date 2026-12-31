package com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.MetodoC3D;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Una tabla por clase: el hijo copia la del padre y reemplaza lo que sobrescribe.
public class TablaMetodos {

    private final Map<String, Map<String, String>> tablas = new LinkedHashMap<>(); // clase -> firma -> funcion
    private final Map<String, String[]> declarados = new LinkedHashMap<>();        // funcion -> {clase, firma}

    public TablaMetodos(List<ClaseC3D> clases) {
        Map<String, ClaseC3D> porNombre = new LinkedHashMap<>();
        for (ClaseC3D c : clases) porNombre.put(c.nombre(), c);
        for (ClaseC3D c : clases) armar(c, porNombre);
    }

    private Map<String, String> armar(ClaseC3D clase, Map<String, ClaseC3D> clases) {
        Map<String, String> lista = tablas.get(clase.nombre());
        if (lista != null) return lista;

        lista = new LinkedHashMap<>();
        if (clase.padre() != null) lista.putAll(armar(clases.get(clase.padre()), clases));
        for (MetodoC3D m : clase.metodos()) {
            if (m.privado()) continue; // un privado no se sobrescribe
            String firma = m.funcion().substring(clase.nombre().length() + 1); // Persona_saludar_Persona -> saludar_Persona
            lista.put(firma, m.funcion());
            declarados.put(m.funcion(), new String[] { clase.nombre(), firma });
        }
        tablas.put(clase.nombre(), lista);
        return lista;
    }

    // Posicion del metodo en la tabla, o -1 si se llama directo.
    public int posicion(String funcion) {
        String[] d = declarados.get(funcion);
        if (d == null) return -1;
        int i = 0;
        for (String firma : tablas.get(d[0]).keySet()) {
            if (firma.equals(d[1])) return i;
            i++;
        }
        return -1;
    }

    public void emitir(EscritorAsm asm) {
        if (tablas.isEmpty()) return;
        asm.directiva(".data");
        asm.instruccion(".align 2");
        tablas.forEach((clase, lista) -> {
            String destinos = lista.isEmpty() ? "0"
                    : String.join(", ", lista.values().stream().map(f -> "fn_" + f).toList());
            asm.directiva("vt_" + clase + ": .word " + destinos);
        });
    }
}