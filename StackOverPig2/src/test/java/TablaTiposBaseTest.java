
import com.example.stack_over_pig2.comun.semantica.EntradaTipo;
import com.example.stack_over_pig2.comun.semantica.TablaTiposBase;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TablaTiposBaseTest {

    @Test
    void registraPrimitivosYReutilizaArreglos() {
        TablaTiposBase t = new TablaTiposBase();
        assertTrue(t.registrarPrimitivo("int", 4));
        assertTrue(t.registrarPrimitivo("double", 8));
        assertFalse(t.registrarPrimitivo("int", 4));           // duplicado

        EntradaTipo a1 = t.obtenerOCrearArreglo("int", 1).orElseThrow();
        EntradaTipo a2 = t.obtenerOCrearArreglo("int", 1).orElseThrow();
        assertSame(a1, a2);                                    // reutilizado
        assertEquals(2, a1.id());
        assertEquals(0, a1.idTipoBase());                      // apunta a int
        assertEquals(8, a1.tamanoBytes());
        assertTrue(a1.esReferencia());

        assertEquals("int[][]", t.obtenerOCrearArreglo("int", 2).orElseThrow().nombre());
        assertTrue(t.obtenerOCrearArreglo("Inexistente", 1).isEmpty());
        assertEquals(4, t.getRegistroCompleto().size());
    }

    @Test
    void claseGuardaPadre() {
        TablaTiposBase t = new TablaTiposBase();
        t.registrarClase("Animal", null, "global");
        t.registrarClase("Perro", "Animal", "global");
        assertEquals("Animal", t.buscar("Perro").orElseThrow().padre());
    }
}