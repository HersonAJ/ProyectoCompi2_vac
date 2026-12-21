package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.CompararTexto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.generador.ConversorTipos;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.comun.expr.Binaria;

import java.util.Map;

/** Convierte una condición en saltos directos. && y || se resuelven por cortocircuito. */
public class GeneradorCondicionesPig {

    private static final Map<String, String> INVERSO =
            Map.of("==", "!=", "!=", "==", "<", ">=", ">=", "<", ">", "<=", "<=", ">");
    private static final Literal VERDADERO = new Literal(true, TiposCanonicos.BOOLEANO);
    private static final Literal FALSO = new Literal(false, TiposCanonicos.BOOLEANO);

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresionesPig expresiones;

    public GeneradorCondicionesPig(CuerpoFuncion cuerpo, GeneradorExpresionesPig expresiones) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
    }

    public void saltarSiFalso(NodoExprComun cond, int etiqueta) { saltar(cond, false, etiqueta); }
    public void saltarSiVerdadero(NodoExprComun cond, int etiqueta) { saltar(cond, true, etiqueta); }

    /** 'a && b' o 'a || b' usado como valor (por ejemplo 'esto ok : bool a && b'). */
    public Operando valorLogico(Binaria b) {
        Temporal t = cuerpo.nuevoTemporal(TiposCanonicos.BOOLEANO);
        int falso = cuerpo.nuevaEtiqueta();
        int fin = cuerpo.nuevaEtiqueta();
        saltar(b, false, falso);
        cuerpo.emitir(new AsignacionVariable(t, VERDADERO));
        cuerpo.emitir(new Salto(fin));
        cuerpo.emitir(new Etiqueta(falso));
        cuerpo.emitir(new AsignacionVariable(t, FALSO));
        cuerpo.emitir(new Etiqueta(fin));
        return t;
    }

    /** Salta a 'etiqueta' cuando la condición vale 'sobreVerdadero'; si no, sigue de largo. */
    private void saltar(NodoExprComun cond, boolean sobreVerdadero, int etiqueta) {
        if (cond instanceof Binaria b) {
            String op = b.operador();
            if (op.equals("&&") || op.equals("||")) { logico(b, sobreVerdadero, etiqueta); return; }
            if (INVERSO.containsKey(op)) { comparacion(b, sobreVerdadero, etiqueta); return; }
        }
        Operando valor = expresiones.generar(cond);
        cuerpo.emitir(new SaltoCondicional(valor, sobreVerdadero ? "!=" : "==", FALSO, etiqueta));
    }

    private void logico(Binaria b, boolean sobreVerdadero, int etiqueta) {
        boolean esAnd = "&&".equals(b.operador());
        if (esAnd != sobreVerdadero) {
            // (&& saltando si falso) o (|| saltando si verdadero): las dos partes saltan al mismo destino
            saltar(b.izquierda(), sobreVerdadero, etiqueta);
            saltar(b.derecha(), sobreVerdadero, etiqueta);
        } else {
            // la primera parte decide: si ya define el resultado, se sale sin saltar
            int fuera = cuerpo.nuevaEtiqueta();
            saltar(b.izquierda(), !sobreVerdadero, fuera);
            saltar(b.derecha(), sobreVerdadero, etiqueta);
            cuerpo.emitir(new Etiqueta(fuera));
        }
    }

    private void comparacion(Binaria b, boolean sobreVerdadero, int etiqueta) {
        Operando izq = expresiones.generar(b.izquierda());
        Operando der = expresiones.generar(b.derecha());
        String op = b.operador();

        if (TiposCanonicos.TEXTO.equals(izq.tipo()) || TiposCanonicos.TEXTO.equals(der.tipo())) {
            Temporal iguales = cuerpo.nuevoTemporal(TiposCanonicos.BOOLEANO);
            cuerpo.emitir(new CompararTexto(iguales, izq, der));
            boolean saltaSiIguales = "==".equals(op) == sobreVerdadero;
            cuerpo.emitir(new SaltoCondicional(iguales, saltaSiIguales ? "!=" : "==", FALSO, etiqueta));
            return;
        }
        ConversorTipos.Par p = ConversorTipos.igualar(cuerpo, izq, der);
        cuerpo.emitir(new SaltoCondicional(p.izquierda(), sobreVerdadero ? op : INVERSO.get(op), p.derecha(), etiqueta));
    }
}