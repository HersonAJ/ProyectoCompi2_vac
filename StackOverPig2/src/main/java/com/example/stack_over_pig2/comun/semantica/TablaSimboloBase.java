package com.example.stack_over_pig2.comun.semantica;

import java.util.*;

public class TablaSimboloBase {

    public static final String AMBITO_GLOBAL = "global";
    public static final String AMBITO_CLASE = "clase";
    public static final String AMBITO_IMPORTADO = "importado";

    public static String ambitoFuncion(String nombre) {
        return "función " + nombre;
    }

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

    private int lineaActual = 0;
    private int columnaActual = 0;

    public TablaSimboloBase() {
        entrarScope(AMBITO_GLOBAL);
    }

    public void posicion(int linea, int columna) {
        this.lineaActual = linea;
        this.columnaActual = columna;
    }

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

    protected boolean declararVariable(String nombre, String tipo, int dimensiones, Integer tamano) {
        SimboloBase simbolo = new SimboloBase(nombre, tipo, dimensiones, tamano);
        if (!agregar(nombre, simbolo)) {
            return false;
        }
        registrar(nombre, dimensiones > 0 ? Categoria.ARREGLO : Categoria.VARIABLE,
                tipo, 0, ambitoActual());
        return true;
    }

    protected boolean declararVariable(String nombre, String tipo) {
        return declararVariable(nombre, tipo, 0, null);
    }

    //registros para la interfaz visual
    protected void registrar(String nombre, Categoria categoria, String tipo,
                             int numParametros, String ambito) {
        registrar(nombre, categoria, tipo, numParametros, ambito, alcanceActual(), null);
    }

    protected void registrar(String nombre, Categoria categoria, String tipo,
                             int numParametros, String ambito, String detalle) {
        registrar(nombre, categoria, tipo, numParametros, ambito, alcanceActual(), detalle);
    }

    protected void registrar(String nombre, Categoria categoria, String tipo,
                             int numParametros, String ambito, int alcance, String detalle) {
        registro.add(new EntradaSimbolo(siguienteId++, nombre, categoria, tipo,
                numParametros, ambito, alcance, lineaActual, columnaActual, detalle));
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

    public static String ambitoMetodo(String nombre) {
        return "metodo " + nombre;
    }

    public static String ambitoConstructor(String nombre) {
        return "constructor " + nombre;
    }
}