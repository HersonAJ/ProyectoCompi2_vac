package com.example.stack_over_pig2.zetariano.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.generador.ExpresionesPropias;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradorExpresiones;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.comun.expr.LlamadaFuncion;
import com.example.stack_over_pig2.zetariano.ast.nodos.expr.*;

/** Expresiones propias de Z. Una llamada 'foo(x)' dentro de una clase es una llamada a un método sobre 'this'. */
public class ExpresionesPropiasZ implements ExpresionesPropias {

    @Override
    public boolean maneja(NodoExprComun expr) {
        return expr instanceof UnariaZ || expr instanceof TernariaZ || expr instanceof LiteralNuloZ
                || expr instanceof ObjetoActualZ || expr instanceof InstanciaObjetoZ
                || expr instanceof LlamadaMetodoSuperZ || expr instanceof ArregloNuevoZ
                || expr instanceof LlamadaFuncion;
    }

    @Override
    public Operando generar(NodoExprComun expr, GeneradorExpresiones base) {
        return switch (expr) {
            case UnariaZ u -> base.unaria(u.operador(), u.operando());
            case TernariaZ t -> base.ternaria(t.condicion(), t.siVerdadero(), t.siFalso());
            case LiteralNuloZ n -> new Literal(null, TiposCanonicos.NULO);
            case ObjetoActualZ o -> base.variable("this");
            case InstanciaObjetoZ i -> base.llamadas().nuevoObjeto(i.tipoClase(), i.argumentos());
            case LlamadaMetodoSuperZ s -> base.llamadas().metodoDelPadre(s.nombre(), s.argumentos());
            case LlamadaFuncion f -> base.llamadas().metodo(base.variable("this"), f.nombre(), f.argumentos());
            case ArregloNuevoZ a -> base.nuevoArreglo(TiposCanonicos.canonico(a.tipoBase()), a.dimensiones());
            default -> throw new IllegalStateException("Z C3D: expresión inesperada " + expr.getClass().getSimpleName());
        };
    }
}