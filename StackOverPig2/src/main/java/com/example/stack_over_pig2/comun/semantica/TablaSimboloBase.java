package com.example.stack_over_pig2.comun.semantica;

import java.util.*;

public class TablaSimboloBase {

    //Scope = una tabla de simbolos por alcance
    protected static class Scope {
        public final String etiqueta;
        public final Map<String, SimboloBase> tabla = new LinkedHashMap<>();

        public Scope(String etiqueta) {
            this.etiqueta = etiqueta;
        }
    }

    protected final Deque<Scope>  pila = new ArrayDeque<>();
    protected final List<EntradaSimbolo> registro = new ArrayList<>();
    protected int siguienteId = 1;

    //operaciones basicas
    public void entrarScope(String etiqueta) {
        pila.push(new Scope(etiqueta));
    }

    public void entrarScope() {
        entrarScope("bloque");
    }

    public void salirScope() {
        if (pila.size() == 1) {
            throw new IllegalStateException("No se puede salir del scope global");
        }
        pila.pop();
    }

    protected String ambitoActual() {
        return pila.peek().etiqueta;
    }

    protected int alcanceActual() {
        return pila.size();
    }

    //insertar y obtenr
    protected boolean agregar(String nombre, SimboloBase simbolo) {
        Scope actual = pila.peek();
        if (actual.tabla.containsKey(nombre)) {
            return false;
        }
        actual.tabla.put(nombre, simbolo);
        return true;
    }

    public Optional<SimboloBase> obtener(String nombre) {
        for (Scope s : pila) {
            SimboloBase v = s.tabla.get(nombre);
            if (v != null) return Optional.of(v);
        }
        return Optional.empty();
    }

    //declaracio de variable
    public boolean declararVariable(String nombre, String tipo, int dimensiones, Integer tamano) {
        SimboloBase simbolo = new SimboloBase(nombre, tipo, dimensiones, tamano);
        if (!agregar(nombre, simbolo)) {
            return false;
        }
        registrar(nombre, Categoria.VARIABLE, tipo, 0, ambitoActual());
        return true;
    }

    public boolean declararVariable(String nombre, String tipo) {
        return declararVariable(nombre, tipo, 0, null);
    }

    //registros para la interfaz visual
    protected void registrar(String nombre, Categoria categoria, String tipo,
                             int numParametros, String ambito) {
        registro.add(new EntradaSimbolo(siguienteId++, nombre, categoria, tipo, numParametros, ambito, alcanceActual()));
    }

    public List<EntradaSimbolo> getRegistroCompleto() {
        return Collections.unmodifiableList(registro);
    }

    //utils
    protected Scope scopeActual() {
        return pila.peek();
    }

    protected boolean existeEnScopeActual(String nombre) {
        return pila.peek().tabla.containsKey(nombre);
    }
}
