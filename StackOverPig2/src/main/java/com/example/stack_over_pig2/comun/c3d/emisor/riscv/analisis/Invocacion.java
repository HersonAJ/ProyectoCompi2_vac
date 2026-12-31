package com.example.stack_over_pig2.comun.c3d.emisor.riscv.analisis;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaConReceptor;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaMetodo;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

import java.util.ArrayList;
import java.util.List;

// Las tres formas de llamada vistas como una sola. El receptor es el primer argumento.
public record Invocacion(String funcion, List<Operando> argumentos, Operando destino, boolean virtual) {

    // null si la cuarteta no es una llamada.
    public static Invocacion de(Cuarteta c) {
        if (c instanceof Llamada l) {
            return new Invocacion(l.funcion(), l.argumentos(), l.destino(), false);
        }
        if (c instanceof LlamadaMetodo m) {
            return new Invocacion(m.funcion(), conReceptor(m.receptor(), m.argumentos()), m.destino(), m.virtual());
        }
        if (c instanceof LlamadaConReceptor r) {
            return new Invocacion(r.metodo(), conReceptor(r.receptor(), r.argumentos()), r.destino(), r.virtual());
        }
        return null;
    }

    private static List<Operando> conReceptor(Operando receptor, List<Operando> argumentos) {
        List<Operando> todos = new ArrayList<>();
        todos.add(receptor);
        todos.addAll(argumentos);
        return todos;
    }
}