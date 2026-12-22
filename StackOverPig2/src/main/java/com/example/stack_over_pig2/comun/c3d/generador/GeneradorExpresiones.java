package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.CompararTexto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.Concatenar;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionUnaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.tipos.PromocionTipos;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.piglatin.c3d.lugares.Lugar;
import com.example.stack_over_pig2.piglatin.c3d.lugares.LugarVariable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Literales, variables, operaciones, comparaciones, concatenación, incrementos y llamadas a funciones. Sirve a los tres lenguajes. */
public class GeneradorExpresiones {

    private static final Set<String> COMPARACIONES = Set.of("==", "!=", "<", ">", "<=", ">=");

    private final CuerpoFuncion cuerpo;
    private final CatalogoFunciones funciones;
    private final ExpresionesPropias propias;
    private GeneradorCondiciones condiciones;   // && y || necesitan saltos
    private ResolvedorLugares lugares;

    public GeneradorExpresiones(CuerpoFuncion cuerpo, CatalogoFunciones funciones, ExpresionesPropias propias) {
        this.cuerpo = cuerpo;
        this.funciones = funciones;
        this.propias = propias;
    }

    public void conectar(GeneradorCondiciones condiciones, ResolvedorLugares lugares) {
        this.condiciones = condiciones;
        this.lugares = lugares;
    }

    /** Devuelve el operando con el valor; null solo para una llamada a una función sin retorno. */
    public Operando generar(NodoExprComun expr) {
        return switch (expr) {
            case LiteralEntero e -> new Literal(e.valor(), TiposCanonicos.ENTERO);
            case LiteralDecimal e -> new Literal(e.valor(), TiposCanonicos.DECIMAL);
            case LiteralCadena e -> new Literal(e.valor(), TiposCanonicos.TEXTO);
            case LiteralCaracter e -> new Literal(e.valor(), TiposCanonicos.CARACTER);
            case LiteralBool e -> new Literal(e.valor(), TiposCanonicos.BOOLEANO);
            case Identificador id -> variable(id);
            case Binaria b -> binaria(b);
            case IncrementoDecremento i -> incremento(i.operando(), i.operador(), i.prefijo());
            case AccesoArray a -> lugares.resolver(a).cargar(cuerpo);
            case AccesoAtributo a -> lugares.resolver(a).cargar(cuerpo);
            case LlamadaFuncion l -> llamadaFuncion(l);
            default -> propias.generar(expr, this).orElseThrow(() -> new UnsupportedOperationException(
                    "C3D: expresión aún no soportada: " + expr.getClass().getSimpleName()));
        };
    }

    public Variable variable(Identificador id) { return variable(id.nombre()); }

    public Variable variable(String nombre) {
        return cuerpo.nombres().resolver(nombre).orElseThrow(() -> new IllegalStateException(
                "C3D: la variable '" + nombre + "' no está declarada en esta función"));
    }

    /** '++x' devuelve x ya incrementada; 'x++' devuelve una copia del valor anterior. */
    public Operando incremento(NodoExprComun operando, String operador, boolean prefijo) {
        Lugar lugar = lugares.resolver(operando);
        Operando actual = lugar.cargar(cuerpo);
        boolean enSitio = lugar instanceof LugarVariable;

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

    /** '-x' o '!x'. Lo usan las expresiones propias de cada lenguaje. */
    public Operando unaria(String operador, NodoExprComun operando) {
        Operando o = generar(operando);
        Temporal t = cuerpo.nuevoTemporal(o.tipo());
        cuerpo.emitir(new OperacionUnaria(t, operador, o));
        return t;
    }

    private Operando llamadaFuncion(LlamadaFuncion l) {
        FirmaFuncion firma = funciones.buscar(l.nombre()).orElseThrow(() -> new IllegalStateException(
                "C3D: función desconocida: " + l.nombre()));
        List<Operando> argumentos = new ArrayList<>();
        for (int i = 0; i < l.argumentos().size(); i++) {
            Operando arg = generar(l.argumentos().get(i));
            argumentos.add(ConversorTipos.a(cuerpo, arg, firma.tiposParametros().get(i)));
        }
        Temporal destino = TiposCanonicos.VACIO.equals(firma.tipoRetorno()) ? null : cuerpo.nuevoTemporal(firma.tipoRetorno());
        cuerpo.emitir(new Llamada(destino, firma.nombre(), argumentos));
        return destino;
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