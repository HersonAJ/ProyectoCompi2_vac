package com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria;

import com.example.stack_over_pig2.comun.c3d.programa.CampoC3D;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Offsets en bytes de los campos de cada estructura.
public class DisposicionRiscV {

    public record Campo(String tipo, int offset, int elementos) { }

    private record Forma(Map<String, Campo> campos, int tamano) { }

    private final Map<String, Forma> formas = new LinkedHashMap<>();

    public DisposicionRiscV(List<EstructuraC3D> estructuras) {
        for (EstructuraC3D e : estructuras) {
            Map<String, Campo> campos = new LinkedHashMap<>();
            int usado = 0;
            for (CampoC3D c : e.campos()) {
                String tipo = TiposCanonicos.canonico(c.tipo());
                int bytes = Tamanos.de(tipo); // un arreglo es un puntero de 4
                int offset = Tamanos.alinear(usado, bytes);
                int elementos = tipo.endsWith("[]") ? c.tamano() : 0;
                campos.put(c.nombre(), new Campo(tipo, offset, elementos));
                usado = offset + bytes;
            }
            formas.put(e.nombre(), new Forma(campos, Math.max(8, Tamanos.alinear(usado, 8))));
        }
    }

    public Campo campo(String estructura, String campo) {
        Campo c = forma(estructura).campos().get(campo);
        if (c == null) throw new IllegalStateException("RISC-V: no existe " + estructura + "." + campo);
        return c;
    }

    public int tamano(String estructura) { return forma(estructura).tamano(); }

    // Campos que necesitan su propio arreglo al reservar la estructura.
    public List<Campo> arreglosFijos(String estructura) {
        List<Campo> res = new ArrayList<>(forma(estructura).campos().values());
        res.removeIf(c -> c.elementos() <= 0);
        return res;
    }

    private Forma forma(String estructura) {
        Forma f = formas.get(estructura);
        if (f == null) throw new UnsupportedOperationException("RISC-V: no es una estructura: " + estructura);
        return f;
    }
}