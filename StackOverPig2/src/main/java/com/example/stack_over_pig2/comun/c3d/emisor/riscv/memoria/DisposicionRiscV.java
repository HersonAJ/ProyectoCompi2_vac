package com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria;

import com.example.stack_over_pig2.comun.c3d.programa.CampoC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Offsets en bytes de estructuras y objetos. Un objeto guarda su tabla de metodos en el byte 0.
public class DisposicionRiscV {

    public record Campo(String tipo, int offset, int elementos) { }

    private record Forma(Map<String, Campo> campos, int usado) { }

    private final Map<String, Forma> formas = new LinkedHashMap<>();
    private final Map<String, ClaseC3D> clases = new LinkedHashMap<>();
    private final TablaMetodos tablas;

    public DisposicionRiscV(ProgramaC3D programa) {
        programa.estructuras().forEach(e -> formas.put(e.nombre(), acomodar(new LinkedHashMap<>(), 0, e.campos())));
        for (ClaseC3D c : programa.clases()) clases.put(c.nombre(), c);
        for (ClaseC3D c : programa.clases()) formaDeClase(c);
        tablas = new TablaMetodos(programa.clases());
    }

    // Primero los campos del padre, con los mismos offsets.
    private Forma formaDeClase(ClaseC3D clase) {
        Forma forma = formas.get(clase.nombre());
        if (forma != null) return forma;

        Forma padre = clase.padre() == null
                ? new Forma(new LinkedHashMap<>(), 4) // los primeros 4 bytes son la tabla
                : formaDeClase(clases.get(clase.padre()));
        forma = acomodar(new LinkedHashMap<>(padre.campos()), padre.usado(), clase.atributos());
        formas.put(clase.nombre(), forma);
        return forma;
    }

    private Forma acomodar(Map<String, Campo> campos, int usado, List<CampoC3D> nuevos) {
        for (CampoC3D c : nuevos) {
            String tipo = TiposCanonicos.canonico(c.tipo());
            int bytes = Tamanos.de(tipo); // arreglos y objetos son punteros de 4
            int offset = Tamanos.alinear(usado, bytes);
            int elementos = tipo.endsWith("[]") ? c.tamano() : 0;
            campos.put(c.nombre(), new Campo(tipo, offset, elementos));
            usado = offset + bytes;
        }
        return new Forma(campos, usado);
    }

    public Campo campo(String tipo, String campo) {
        Campo c = forma(tipo).campos().get(campo);
        if (c == null) throw new IllegalStateException("RISC-V: no existe " + tipo + "." + campo);
        return c;
    }

    public int tamano(String tipo) { return Math.max(8, Tamanos.alinear(forma(tipo).usado(), 8)); }

    // Campos de estructura que necesitan su propio arreglo al reservarla.
    public List<Campo> arreglosFijos(String estructura) {
        List<Campo> res = new ArrayList<>(forma(estructura).campos().values());
        res.removeIf(c -> c.elementos() <= 0);
        return res;
    }

    public TablaMetodos tablas() { return tablas; }

    private Forma forma(String tipo) {
        Forma f = formas.get(tipo);
        if (f == null) throw new IllegalStateException("RISC-V: tipo sin campos: " + tipo);
        return f;
    }
}