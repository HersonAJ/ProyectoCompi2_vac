
import com.example.stack_over_pig2.c3d.GeneradorCuartetas;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import com.example.stack_over_pig2.comun.expr.AccesoArray;
import com.example.stack_over_pig2.comun.expr.Binaria;
import com.example.stack_over_pig2.comun.expr.Identificador;
import com.example.stack_over_pig2.comun.expr.LiteralEntero;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoProgramaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeneradorCuartetasPigTest {

    private final TablaSimbolosPig tabla = new TablaSimbolosPig();

    private List<String> generar(List<NodoSentenciaComun> main) {
        ProgramaC3D p = new GeneradorCuartetas().generar(new NodoProgramaP(1, 1, List.of(), List.of(), main), tabla);
        System.out.println(p.volcar());
        return p.funciones().get(0).cuartetas().stream().map(Cuarteta::texto).toList();
    }

    private LiteralEntero n(int v) { return new LiteralEntero(1, 1, v); }

    @Test
    void aritmeticaCon3Operaciones() {
        // esto x : numerus 10 * 20 + 100;
        var expr = new Binaria(1, 1, "+", new Binaria(1, 1, "*", n(10), n(20)), n(100));
        var d = new DeclaracionVariableP(1, 1, "numerus", "x", expr);

        assertEquals(List.of("t1 = 10 * 20", "t2 = t1 + 100", "x = t2"), generar(List.of(d)));
    }

    @Test
    void cicloConCortocircuito() {
        // esto a : numerus 0;  dum (a < 3 && a != 1) { a++; }
        var decl = new DeclaracionVariableP(1, 1, "numerus", "a", n(0));
        var a = new Identificador(1, 1, "a");
        var cond = new Binaria(1, 1, "&&", new Binaria(1, 1, "<", a, n(3)), new Binaria(1, 1, "!=", a, n(1)));
        var incremento = new IncrementoDecrementoP(1, 1, "++", a, false);
        var ciclo = new CicloDumP(1, 1, cond, List.of(incremento));

        assertEquals(List.of("a = 0", "L1:", "if a >= 3 goto L2", "if a == 1 goto L2",
                "a = a + 1", "goto L1", "L2:"), generar(List.of(decl, ciclo)));
    }

    @Test
    void elementoDeArregloSeLeeYSeEscribe() {
        // series acciones[2] : numerus;   acciones[1] = acciones[0] + 5;
        var decl = new DeclaracionArregloP(1, 1, "numerus", "acciones", 2, List.of());
        var acciones = new Identificador(1, 1, "acciones");
        var valor = new Binaria(1, 1, "+", new AccesoArray(1, 1, acciones, n(0)), n(5));
        var asignacion = new AsignacionP(1, 1, new AccesoArray(1, 1, acciones, n(1)), valor);

        assertEquals(List.of("acciones = nuevo entero[2]", "t1 = acciones[0]", "t2 = t1 + 5",
                "acciones[1] = t2"), generar(List.of(decl, asignacion)));
    }

    @Test
    void estructuraConArregloSeCopiaPorValor() {
        // estructura Estadisticas { rondas, acciones[3] } importada de un .y
        tabla.declararEstructura("Estadisticas",
                new java.util.LinkedHashMap<>(java.util.Map.of("rondas", "numerus")) {{ put("acciones", "numerus"); }},
                new java.util.LinkedHashMap<>(java.util.Map.of("rondas", 0)) {{ put("acciones", 1); }},
                new java.util.LinkedHashMap<>(java.util.Map.of("rondas", 0)) {{ put("acciones", 3); }});

        // series acciones[3] : numerus {1, 2, 3};   esto stats : Estadisticas {0, acciones};
        var arreglo = new DeclaracionArregloP(1, 1, "numerus", "acciones", 3, List.of(n(1), n(2), n(3)));
        var stats = new DeclaracionStructP(1, 1, "Estadisticas", "stats",
                List.of(n(0), new Identificador(1, 1, "acciones")));

        assertEquals(List.of("acciones = nuevo entero[3]", "acciones[0] = 1", "acciones[1] = 2", "acciones[2] = 3",
                "stats = reserva Estadisticas", "stats.rondas = 0", "t1 = stats.acciones",
                "t2 = 0", "L1:", "if t2 >= 3 goto L2", "t3 = acciones[t2]", "t1[t2] = t3",
                "t2 = t2 + 1", "goto L1", "L2:"), generar(List.of(arreglo, stats)));
    }
}