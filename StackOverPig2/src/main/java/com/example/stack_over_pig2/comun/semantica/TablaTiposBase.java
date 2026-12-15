package com.example.stack_over_pig2.comun.semantica;

import java.util.*;

public class TablaTiposBase {

    public static final int BYTES_REFERENCIA = 8;

    // lista ordenada por ID (para la vista) e índice por nombre (para buscar)
    protected final List<EntradaTipo> entradas = new ArrayList<>();
    protected final Map<String, EntradaTipo> porNombre = new LinkedHashMap<>();

    // REGISTRO
    /** Devuelve false si el nombre ya existe. */
    public boolean registrarPrimitivo(String nombre, int bytes) {
        return agregar(nombre, CategoriaTipo.PRIMITIVO, null, null, 0, bytes, false,
                TablaSimboloBase.AMBITO_GLOBAL);
    }

    public boolean registrarEstructura(String nombre, String ambito) {
        return agregar(nombre, CategoriaTipo.ESTRUCTURA, null, null, 0, BYTES_REFERENCIA, true, ambito);
    }

    /** 'padre' puede ser null; se guarda el nombre porque el padre puede registrarse después. */
    public boolean registrarClase(String nombre, String padre, String ambito) {
        return agregar(nombre, CategoriaTipo.CLASE, null, padre, 0, BYTES_REFERENCIA, true, ambito);
    }

    /**
     * Devuelve el tipo arreglo 'base[]...[]' con 'dimensiones' corchetes; lo crea si no existía.
     * Vacío si el tipo base no está registrado o si base es a su vez un arreglo.
     */
    public Optional<EntradaTipo> obtenerOCrearArreglo(String nombreBase, int dimensiones) {
        if (dimensiones < 1) return Optional.empty();
        EntradaTipo base = porNombre.get(nombreBase);
        if (base == null || base.categoria() == CategoriaTipo.ARREGLO) return Optional.empty();

        String nombre = nombreBase + "[]".repeat(dimensiones);
        EntradaTipo existente = porNombre.get(nombre);
        if (existente != null) return Optional.of(existente);

        agregar(nombre, CategoriaTipo.ARREGLO, base.id(), null, dimensiones,
                BYTES_REFERENCIA, true, base.ambito());
        return Optional.of(porNombre.get(nombre));
    }

    // CONSULTA
    public Optional<EntradaTipo> buscar(String nombre) {
        return Optional.ofNullable(porNombre.get(nombre));
    }

    public boolean existe(String nombre) {
        return porNombre.containsKey(nombre);
    }

    public List<EntradaTipo> getRegistroCompleto() {
        return Collections.unmodifiableList(entradas);
    }
    /** Tipo "primitivo" del lenguaje que en memoria es una referencia (cadenas): 8 bytes, esReferencia = true. */
    public boolean registrarCadena(String nombre) {
        return agregar(nombre, CategoriaTipo.PRIMITIVO, null, null, 0, BYTES_REFERENCIA, true,
                TablaSimboloBase.AMBITO_GLOBAL);
    }


    // INTERNO
    private boolean agregar(String nombre, CategoriaTipo categoria, Integer idTipoBase, String padre,
                            int dimensiones, int bytes, boolean esReferencia, String ambito) {
        if (porNombre.containsKey(nombre)) return false;
        EntradaTipo e = new EntradaTipo(entradas.size(), nombre, categoria, idTipoBase, padre,
                dimensiones, bytes, esReferencia, ambito);
        entradas.add(e);
        porNombre.put(nombre, e);
        return true;
    }
}