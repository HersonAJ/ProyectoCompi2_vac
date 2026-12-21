package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.*;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.generador.ConversorTipos;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.tipos.PromocionTipos;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.UnariaP;
import com.example.stack_over_pig2.piglatin.c3d.lugares.Lugar;
import com.example.stack_over_pig2.piglatin.c3d.lugares.LugarVariable;

import java.util.Set;

/** Literales, variables, operaciones aritméticas, comparaciones, concatenación e incremento. */
public class GeneradorExpresionesPig {

    private static final Set<String> COMPARACIONES = Set.of("==", "!=", "<", ">", "<=", ">=");

    private final CuerpoFuncion cuerpo;
    private GeneradorCondicionesPig condiciones;   // se conecta después: && y || necesitan saltos
    private ResolvedorLugares lugares;

    public GeneradorExpresionesPig(CuerpoFuncion cuerpo) { this.cuerpo = cuerpo; }

    public void conectar(GeneradorCondicionesPig condiciones, ResolvedorLugares lugares) {
        this.condiciones = condiciones;
        this.lugares = lugares;
    }

    public Operando generar(NodoExprComun expr) {
        return switch (expr) {
            case LiteralEntero e -> new Literal(e.valor(), TiposCanonicos.ENTERO);
            case LiteralDecimal e -> new Literal(e.valor(), TiposCanonicos.DECIMAL);
            case LiteralCadena e -> new Literal(e.valor(), TiposCanonicos.TEXTO);
            case LiteralCaracter e -> new Literal(e.valor(), TiposCanonicos.CARACTER);
            case LiteralBool e -> new Literal(e.valor(), TiposCanonicos.BOOLEANO);
            case Identificador id -> variable(id);
            case AccesoArray a -> lugares.resolver(a).cargar(cuerpo);
            case AccesoAtributo a -> lugares.resolver(a).cargar(cuerpo);
            case UnariaP u -> unaria(u);
            case Binaria b -> binaria(b);
            case IncrementoDecremento i -> incremento(i.operando(), i.operador(), i.prefijo());
            default -> throw new UnsupportedOperationException(
                    "Pig C3D: expresión aún no soportada: " + expr.getClass().getSimpleName());
        };
    }

    public Variable variable(Identificador id) {
        return cuerpo.nombres().resolver(id.nombre()).orElseThrow(() -> new IllegalStateException(
                "Pig C3D: la variable '" + id.nombre() + "' no está declarada en esta función"));
    }

    /** '++x' devuelve x ya incrementada; 'x++' devuelve una copia del valor anterior. */
    public Operando incremento(NodoExprComun operando, String operador, boolean prefijo) {
        Lugar lugar = lugares.resolver(operando);
        Operando actual = lugar.cargar(cuerpo);
        boolean enSitio = lugar instanceof LugarVariable;          // una variable se incrementa sobre sí misma

        Operando anterior = null;
        if (!prefijo) {
            Temporal copia = cuerpo.nuevoTemporal(actual.tipo());
            cuerpo.emitir(new AsignacionVariable(copia, actual));
            anterior = copia;
        }
        Operando resultado = enSitio ? actual : cuerpo.nuevoTemporal(actual.tipo());
        cuerpo.emitir(new OperacionBinaria(resultado, actual, "++".equals(operador) ? "+" : "-", unoDe(actual.tipo())));
        if (!enSitio) lugar.guardar(cuerpo, resultado);
        return prefijo ? resultado : anterior;
    }

    private Operando unaria(UnariaP u) {
        Operando o = generar(u.operando());
        Temporal t = cuerpo.nuevoTemporal(o.tipo());
        cuerpo.emitir(new OperacionUnaria(t, u.operador(), o));
        return t;
    }

    private Operando binaria(Binaria b) {
        String op = b.operador();
        if (op.equals("&&") || op.equals("||")) return condiciones.valorLogico(b);

        Operando izq = generar(b.izquierda());
        Operando der = generar(b.derecha());
        if (COMPARACIONES.contains(op)) return comparacion(op, izq, der);
        if (op.equals("+") && (esTexto(izq) || esTexto(der))) return concatenacion(izq, der);
        return aritmetica(op, izq, der);
    }

    private Operando aritmetica(String op, Operando izq, Operando der) {
        ConversorTipos.Par p = ConversorTipos.igualar(cuerpo, izq, der);
        Temporal t = cuerpo.nuevoTemporal(PromocionTipos.resultado(p.izquierda().tipo(), p.derecha().tipo()));
        cuerpo.emitir(new OperacionBinaria(t, p.izquierda(), op, p.derecha()));
        return t;
    }

    private Operando comparacion(String op, Operando izq, Operando der) {
        if (esTexto(izq) || esTexto(der)) {
            Temporal iguales = cuerpo.nuevoTemporal(TiposCanonicos.BOOLEANO);
            cuerpo.emitir(new CompararTexto(iguales, izq, der));
            if (!op.equals("!=")) return iguales;
            Temporal negado = cuerpo.nuevoTemporal(TiposCanonicos.BOOLEANO);
            cuerpo.emitir(new OperacionUnaria(negado, "!", iguales));
            return negado;
        }
        ConversorTipos.Par p = ConversorTipos.igualar(cuerpo, izq, der);
        Temporal t = cuerpo.nuevoTemporal(TiposCanonicos.BOOLEANO);
        cuerpo.emitir(new OperacionBinaria(t, p.izquierda(), op, p.derecha()));
        return t;
    }

    private Operando concatenacion(Operando izq, Operando der) {
        Operando l = ConversorTipos.a(cuerpo, izq, TiposCanonicos.TEXTO);
        Operando r = ConversorTipos.a(cuerpo, der, TiposCanonicos.TEXTO);
        Temporal t = cuerpo.nuevoTemporal(TiposCanonicos.TEXTO);
        cuerpo.emitir(new Concatenar(t, l, r));
        return t;
    }

    private boolean esTexto(Operando o) { return TiposCanonicos.TEXTO.equals(o.tipo()); }

    private Literal unoDe(String tipo) {
        return TiposCanonicos.DECIMAL.equals(tipo)
                ? new Literal(1.0, TiposCanonicos.DECIMAL) : new Literal(1, TiposCanonicos.ENTERO);
    }
}