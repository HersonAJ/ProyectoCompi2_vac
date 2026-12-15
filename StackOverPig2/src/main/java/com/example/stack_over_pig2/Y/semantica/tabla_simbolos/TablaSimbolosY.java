package com.example.stack_over_pig2.Y.semantica.tabla_simbolos;

import com.example.stack_over_pig2.comun.semantica.Categoria;
import com.example.stack_over_pig2.comun.semantica.SimboloBase;
import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;

import java.util.*;

public class TablaSimbolosY  extends TablaSimboloBase {

    private final Map<String, DefinicionEstructura> estructuras = new LinkedHashMap<>();
    private final Map<String, DefinicionFuncion> funciones = new LinkedHashMap<>();

    private final Map<String, SimboloVariableY> detalleVariables = new LinkedHashMap<>();

    public TablaSimbolosY() {
        super();
    }

    //variables  con detalles Y
    public boolean declararVariable(String nombre, String tipo, boolean esArreglo, int dimensiones,
                                    boolean esEstructura, String tipoEstructura,
                                    List<Integer> tamanos, boolean esReferencia) {
        if (!agregar(nombre, new SimboloBase(nombre, tipo, dimensiones, null))) {
            return false;
        }
        detalleVariables.put(nombre, new SimboloVariableY(nombre, tipo, esArreglo, dimensiones, esEstructura, tipoEstructura, tamanos, esReferencia));
        registrar(nombre, esArreglo ? Categoria.ARREGLO : Categoria.VARIABLE, tipo, 0, ambitoActual());
        return true;
    }

    @Override
    public boolean declararVariable(String nombre, String tipo) {
        return declararVariable(nombre, tipo, false,0, false, null, List.of(), false);
    }

    public Optional<SimboloVariableY> buscarVariableY(String nombre) {
        return Optional.ofNullable(detalleVariables.get(nombre));
    }

    //estructuras
    public boolean declaracionEstructura(String nombre, List<AtributoEstructura> atributosLista) {
        if (estructuras.containsKey(nombre)) return false;
        Map<String, String> atributos = new LinkedHashMap<>();
        for (AtributoEstructura a : atributosLista) {
            if (atributos.containsKey(a.nombre())) return false;
            atributos.put(a.nombre(), a.tipo());
        }
        estructuras.put(nombre, new DefinicionEstructura(nombre, atributos));
        registrar(nombre, Categoria.ESTRUCTURA_DEF, "estructura", atributos.size(), ambitoActual());
        return true;
    }

    public Optional<DefinicionEstructura> buscarEstructura(String nombre) {
        return Optional.ofNullable(estructuras.get(nombre));
    }

    //funciones
    public boolean declararFuncion(String nombre, List<Parametro> parametros, String tipoRetorno) {
        if (funciones.containsKey(nombre)) return false;
        funciones.put(nombre, new DefinicionFuncion(nombre, parametros, tipoRetorno));
        registrar(nombre, Categoria.FUNCION, tipoRetorno, parametros.size(), AMBITO_GLOBAL);
        return true;
    }

    public Optional<DefinicionFuncion> buscarFuncion(String nombre) {
        return Optional.ofNullable(funciones.get(nombre));
    }

    public Map<String, DefinicionFuncion> getFunciones() {
        return Collections.unmodifiableMap(funciones);
    }
}
