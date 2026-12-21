
import com.example.stack_over_pig2.c3d.GeneradorCuartetas;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import com.example.stack_over_pig2.comun.expr.Binaria;
import com.example.stack_over_pig2.comun.expr.Identificador;
import com.example.stack_over_pig2.comun.expr.LiteralEntero;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoProgramaP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeneradorCuartetasPigTest {

    private List<String> generar(List<NodoSentenciaComun> main) {
        ProgramaC3D p = new GeneradorCuartetas().generar(new NodoProgramaP(1, 1, List.of(), List.of(), main));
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
}