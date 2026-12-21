package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.c3d.operandos.Variable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Qué variable del C3D corresponde a cada nombre del fuente, respetando scopes. Renombra los repetidos (i, i_2...). */
public class TablaNombresLocales {

    private final Deque<Map<String, Variable>> scopes = new ArrayDeque<>();
    private final Map<String, Integer> usos = new HashMap<>();

    public TablaNombresLocales() { entrarScope(); }

    public void entrarScope() { scopes.push(new HashMap<>()); }
    public void salirScope() { scopes.pop(); }

    public Variable declarar(String nombre, String tipo) {
        int n = usos.merge(nombre, 1, Integer::sum);
        Variable v = new Variable(n == 1 ? nombre : nombre + "_" + n, tipo);
        scopes.peek().put(nombre, v);
        return v;
    }

    public Optional<Variable> resolver(String nombre) {
        for (Map<String, Variable> scope : scopes) {
            Variable v = scope.get(nombre);
            if (v != null) return Optional.of(v);
        }
        return Optional.empty();
    }
}