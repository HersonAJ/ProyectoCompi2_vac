package com.example.stack_over_pig2.zetariano.semantica.tabla_tipos;

import com.example.stack_over_pig2.comun.semantica.CategoriaTipo;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class  TablaTiposZTest {

    @Test
    void cargaPrimitivosYClases() {
        TablaTiposZ t = new TablaTiposZ();
        t.getRegistroCompleto().forEach(e -> System.out.println(e.id() + " " + e.nombre()));

        assertEquals(5, t.getRegistroCompleto().size());
        assertTrue(t.existe("int"), "falta int");
        assertEquals(4, t.buscar("int").orElseThrow().tamanoBytes());
        assertTrue(t.existe("String"), "falta String");
        assertTrue(t.buscar("String").orElseThrow().esReferencia());

        assertTrue(t.declararClase("Perro", "Animal"), "declararClase devolvió false");
        assertEquals(CategoriaTipo.CLASE, t.buscar("Perro").orElseThrow().categoria());
        assertEquals("Animal", t.buscar("Perro").orElseThrow().padre());

        // 5 primitivos (IDs 0-4) + Perro (ID 5): int[] es el ID 6
        assertEquals(6, t.obtenerOCrearArreglo("int", 1).orElseThrow().id());
    }
}