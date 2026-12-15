package com.example.stack_over_pig2.Y.semantica.tabla_simbolos;

import com.example.stack_over_pig2.comun.semantica.Categoria;
import com.example.stack_over_pig2.comun.semantica.SimboloBase;
import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;

import java.util.*;

public class TablaSimbolosY  extends TablaSimboloBase {


    private final Map<Scope, Map<String, DefinicionEstructura>> estructurasPorScope = new IdentityHashMap<>();
    private final Map<Scope, Map<String, SimboloVariableY>> variablesPorScope = new IdentityHashMap<>();
    private final Map<String, DefinicionFuncion> funciones = new LinkedHashMap<>();

    public TablaSimbolosY() {
        super();
    }

    /** Etiqueta del scope actual (para que la tabla de tipos use el mismo ámbito). */
    public String getAmbitoActual() {
        return ambitoActual();
    }

    // VARIABLES
    @Override
    public boolean declararVariable(String nombre, String tipo) {
        return declararVariable(nombre, tipo, false, 0, false, null, List.of(), false);
    }

    public boolean declararVariable(String nombre, String tipo, boolean esArreglo, int dimensiones,
                                    boolean esEstructura, String tipoEstructura, List<Integer> tamanos) {
        return declararVariable(nombre, tipo, esArreglo, dimensiones, esEstructura, tipoEstructura, tamanos, false);
    }

    public boolean declararVariable(String nombre, String tipo, boolean esArreglo, int dimensiones,
                                    boolean esEstructura, String tipoEstructura,
                                    List<Integer> tamanos, boolean esReferencia) {
        if (!agregar(nombre, new SimboloBase(nombre, tipo, dimensiones, null))) {
            return false;
        }
        variablesPorScope.computeIfAbsent(scopeActual(), k -> new LinkedHashMap<>())
                .put(nombre, new SimboloVariableY(nombre, tipo, esArreglo, dimensiones,
                        esEstructura, tipoEstructura, tamanos, esReferencia));

        String tipoMostrado = tipo != null ? tipo : tipoEstructura;
        registrar(nombre, esArreglo ? Categoria.ARREGLO : Categoria.VARIABLE, tipoMostrado, 0,
                ambitoActual(), detalleVariable(esArreglo, dimensiones, tamanos, esReferencia));
        return true;
    }

    private String detalleVariable(boolean esArreglo, int dimensiones, List<Integer> tamanos, boolean esReferencia) {
        List<String> partes = new ArrayList<>();
        if (esArreglo) partes.add(dimensiones + " dim., tamaños " + tamanos);
        if (esReferencia) partes.add("por referencia");
        return partes.isEmpty() ? null : String.join("; ", partes);
    }

    /** Busca desde el scope actual hacia arriba. */
    public Optional<SimboloVariableY> buscarVariableY(String nombre) {
        for (Scope s : pila) {
            Map<String, SimboloVariableY> m = variablesPorScope.get(s);
            if (m != null && m.containsKey(nombre)) return Optional.of(m.get(nombre));
        }
        return Optional.empty();
    }

    // ESTRUCTURAS (por scope: las locales de una función no se ven fuera)
    public boolean declaracionEstructura(String nombre, List<AtributoEstructura> atributosLista) {
        Map<String, DefinicionEstructura> delScope =
                estructurasPorScope.computeIfAbsent(scopeActual(), k -> new LinkedHashMap<>());
        if (delScope.containsKey(nombre)) return false;

        Map<String, String> atributos = new LinkedHashMap<>();
        for (AtributoEstructura a : atributosLista) {
            if (atributos.containsKey(a.nombre())) return false; // atributo repetido
            atributos.put(a.nombre(), a.tipo());
        }
        delScope.put(nombre, new DefinicionEstructura(nombre, atributos));

        String detalle = atributosLista.stream()
                .map(a -> a.nombre() + ": " + a.tipo())
                .reduce((x, y) -> x + ", " + y).orElse(null);
        registrar(nombre, Categoria.ESTRUCTURA_DEF, "estructura", atributos.size(), ambitoActual(), detalle);
        return true;
    }

    /** Busca desde el scope actual hacia arriba (incluye estructuras locales de la función). */
    public Optional<DefinicionEstructura> buscarEstructura(String nombre) {
        for (Scope s : pila) {
            Map<String, DefinicionEstructura> m = estructurasPorScope.get(s);
            if (m != null && m.containsKey(nombre)) return Optional.of(m.get(nombre));
        }
        return Optional.empty();
    }

    // FUNCIONES (siempre globales)
    public boolean declararFuncion(String nombre, List<Parametro> parametros, String tipoRetorno) {
        if (funciones.containsKey(nombre)) return false;
        DefinicionFuncion def = new DefinicionFuncion(nombre, parametros, tipoRetorno);
        funciones.put(nombre, def);
        registrar(nombre, Categoria.FUNCION, tipoRetorno, parametros.size(), AMBITO_GLOBAL,
                "(" + String.join(", ", def.tipoParametros()) + ")");
        return true;
    }

    public Optional<DefinicionFuncion> buscarFuncion(String nombre) {
        return Optional.ofNullable(funciones.get(nombre));
    }

    public Map<String, DefinicionFuncion> getFunciones() {
        return Collections.unmodifiableMap(funciones);
    }
}