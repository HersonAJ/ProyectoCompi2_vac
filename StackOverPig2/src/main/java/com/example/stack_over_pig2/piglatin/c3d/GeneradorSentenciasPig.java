package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.generador.ConversorTipos;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradorBloque;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.comun.expr.Identificador;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.InstanciaObjetoP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.LiteralNuloP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;

import java.util.List;

/** Recorre las sentencias de Pig. El control de flujo lo delega en GeneradorControlPig. */
public class GeneradorSentenciasPig implements GeneradorBloque {

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresionesPig expresiones;
    private final GeneradorControlPig control;

    public GeneradorSentenciasPig(CuerpoFuncion cuerpo, GeneradorExpresionesPig expresiones,
                                  GeneradorCondicionesPig condiciones) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
        this.control = new GeneradorControlPig(cuerpo, condiciones, this);
    }

    @Override
    public void generarBloque(List<NodoSentenciaComun> sentencias) {
        for (NodoSentenciaComun s : sentencias) generarSentencia(s);
    }

    @Override
    public void generarSentencia(NodoSentenciaComun s) {
        switch (s) {
            case DeclaracionVariableP d -> declaracionVariable(d);
            case AsignacionP a -> asignacion(a);
            case IncrementoDecrementoP i -> expresiones.incremento(i.operando(), i.operador(), true);
            case CondicionalP c -> control.condicional(c);
            case CicloDumP c -> control.cicloDum(c);
            case CicloFacereP c -> control.cicloFacere(c);
            case CicloPerP c -> control.cicloPer(c);
            case InterrupcionCicloP i -> control.interrupcion(i);
            case LecturaP l -> lectura(l);
            case EscrituraP e -> escritura(e);
            default -> throw new UnsupportedOperationException(
                    "Pig C3D: sentencia aún no soportada: " + s.getClass().getSimpleName());
        }
    }

    private void declaracionVariable(DeclaracionVariableP d) {
        if (d.inicializacion() instanceof InstanciaObjetoP || d.inicializacion() instanceof LiteralNuloP) {
            throw new UnsupportedOperationException("Pig C3D: los objetos van en el paso de clases");
        }
        // el inicializador se genera antes de declarar el nombre
        Operando valor = d.inicializacion() == null ? null : expresiones.generar(d.inicializacion());
        String tipo = d.tipo() != null ? TiposCanonicos.canonico(d.tipo()) : valor.tipo();
        Variable v = cuerpo.nombres().declarar(d.nombre(), tipo);
        Operando inicial = valor == null ? valorPorDefecto(tipo) : ConversorTipos.a(cuerpo, valor, tipo);
        cuerpo.emitir(new AsignacionVariable(v, inicial));
    }

    private void asignacion(AsignacionP a) {
        if (!(a.destino() instanceof Identificador id)) {
            throw new UnsupportedOperationException("Pig C3D: asignar a arreglos o atributos va en el paso de arreglos");
        }
        Variable destino = expresiones.variable(id);
        Operando valor = ConversorTipos.a(cuerpo, expresiones.generar(a.valor()), destino.tipo());
        cuerpo.emitir(new AsignacionVariable(destino, valor));
    }

    private void lectura(LecturaP l) {
        if (l.variable() == null) return;
        cuerpo.emitir(new LeerConsola(expresiones.variable(new Identificador(l.linea(), l.columna(), l.variable()))));
    }

    /** '>> a >> b;' escribe cada valor sin salto de línea (igual que el generador anterior). */
    private void escritura(EscrituraP e) {
        for (NodoExprComun valor : e.valores()) {
            cuerpo.emitir(new ImprimirConsola(expresiones.generar(valor), false));
        }
    }

    private Operando valorPorDefecto(String tipo) {
        return switch (tipo) {
            case TiposCanonicos.DECIMAL -> new Literal(0.0, tipo);
            case TiposCanonicos.CARACTER -> new Literal("\\0", tipo);
            case TiposCanonicos.BOOLEANO -> new Literal(false, tipo);
            case TiposCanonicos.TEXTO -> new Literal("", tipo);
            default -> new Literal(0, TiposCanonicos.ENTERO);
        };
    }
}