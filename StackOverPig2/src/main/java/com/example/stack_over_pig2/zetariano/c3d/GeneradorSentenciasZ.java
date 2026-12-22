package com.example.stack_over_pig2.zetariano.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.*;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.comun.expr.IncrementoDecremento;
import com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras;
import com.example.stack_over_pig2.comun.sentencias.CicloMientras;
import com.example.stack_over_pig2.piglatin.c3d.lugares.Lugar;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.expr.ListaLiteralZ;

import java.util.List;

/** Recorre las sentencias de Z y reparte cada una a los generadores comunes. */
public class GeneradorSentenciasZ implements GeneradorBloque {

    private final CuerpoFuncion cuerpo;
    private final GeneradoresComunes g;

    public GeneradorSentenciasZ(CuerpoFuncion cuerpo, GeneradoresComunes g) {
        this.cuerpo = cuerpo;
        this.g = g;
        g.conectar(this);
    }

    @Override
    public void generarBloque(List<NodoSentenciaComun> sentencias) {
        for (NodoSentenciaComun s : sentencias) generarSentencia(s);
    }

    @Override
    public void generarSentencia(NodoSentenciaComun s) {
        switch (s) {
            case DeclaracionVariableZ d -> declaracion(d);
            case AsignacionZ a -> asignacion(a);
            case ExpresionComoSentenciaZ e -> expresionComoSentencia(e.expresion());
            case CondicionalZ c -> g.control().condicional(c.condicion(), c.cuerpoSi(), List.of(), c.cuerpoSino());
            case SwitchZ sw -> seleccion(sw);
            case CicloParaZ c -> g.control().para(
                    () -> { if (c.inicializacion() != null) generarSentencia(c.inicializacion()); },
                    c.condicion(),
                    () -> { if (c.actualizacion() != null) generarSentencia(c.actualizacion()); },
                    c.cuerpo());
            case CicloMientras c -> g.control().mientras(c.condicion(), c.cuerpo());
            case CicloHacerMientras c -> g.control().hacerMientras(c.cuerpo(), c.condicion());
            case RetornoZ r -> retorno(r);
            case ImprimirZ i -> cuerpo.emitir(new ImprimirConsola(g.expresiones().generar(i.expresion()), i.saltoDeLinea()));
            case LeerZ l -> cuerpo.emitir(new LeerConsola(cuerpo.nuevoTemporal(TiposCanonicos.TEXTO)));   // readln(): consume una línea
            case RomperZ r -> g.control().romper();
            case ContinuarZ c -> g.control().continuar();
            case LlamadaSuperConstructorZ sup -> g.llamadas().superConstructor(sup.argumentos());
            default -> throw new UnsupportedOperationException(
                    "Z C3D: sentencia aún no soportada: " + s.getClass().getSimpleName());
        }
    }

    /** 'int[] a = {1, 2, 3};' crea el arreglo con su tamaño; en los demás casos es una variable más. */
    private void declaracion(DeclaracionVariableZ d) {
        if (d.inicializacion() instanceof ListaLiteralZ lista) {
            g.declaraciones().arreglo(d.tipo(), d.nombre(), lista.elementos().size(), lista.elementos());
            return;
        }
        g.declaraciones().variable(d.tipo() + "[]".repeat(d.dimensiones()), d.nombre(), d.inicializacion());
    }

    /** '=' va al generador común. '+=', '-=' y '*=' leen el lugar una sola vez y escriben el resultado. */
    private void asignacion(AsignacionZ a) {
        if ("=".equals(a.operador())) {
            g.asignaciones().asignar(a.destino(), a.valor());
            return;
        }
        String operador = a.operador().substring(0, 1);
        Lugar lugar = g.lugares().resolver(a.destino());
        Operando actual = lugar.cargar(cuerpo);
        Operando valor = g.expresiones().generar(a.valor());
        Operando resultado = g.expresiones().operar(operador, actual, valor);
        lugar.guardar(cuerpo, ConversorTipos.a(cuerpo, resultado, lugar.tipo()));
    }

    /** Como sentencia, 'x++' no necesita guardar el valor anterior. */
    private void expresionComoSentencia(NodoExprComun expr) {
        if (expr instanceof IncrementoDecremento i) g.expresiones().incremento(i.operando(), i.operador(), true);
        else g.expresiones().generar(expr);
    }

    private void seleccion(SwitchZ s) {
        List<GeneradorSwitch.Caso> casos = s.casos().stream()
                .map(c -> new GeneradorSwitch.Caso(c.valor(), c.cuerpo())).toList();
        g.seleccion().generar(s.expresion(), casos, s.casoDefault() == null ? null : s.casoDefault().cuerpo());
    }

    private void retorno(RetornoZ r) {
        Operando valor = r.valor() == null ? null
                : ConversorTipos.a(cuerpo, g.expresiones().generar(r.valor()), cuerpo.tipoRetorno());
        cuerpo.emitir(new RetornoFuncion(valor));
    }
}