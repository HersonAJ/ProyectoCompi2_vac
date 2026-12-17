package com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos;

import com.example.stack_over_pig2.comun.semantica.Categoria;
import com.example.stack_over_pig2.comun.semantica.SimboloBase;
import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;
import com.example.stack_over_pig2.zetariano.ast.nodos.Visibilidad;

import java.util.*;

public class TablaSimbolosZ extends TablaSimboloBase {

    private String nombreClase;
    private String superclase;
    private Visibilidad visibilidadClase;
    private final Map<String, SimboloAtributo> atributos = new LinkedHashMap<>();
    private final Map<String, List<Firma>> constructores = new LinkedHashMap<>();
    private final Map<String, List<Firma>> metodos = new LinkedHashMap<>();
    private final Map<String, DefinicionClaseExterna> clasesExternas = new LinkedHashMap<>();

    private final Map<Scope, Map<String, SimboloVariableZ>> variablesPorScope = new IdentityHashMap<>();

    private final JerarquiaClases jerarquia = new JerarquiaClases(this::superclaseDe);

    private String paquete = "";


    public TablaSimbolosZ() {
        super();
    }

    // VARIABLES LOCALES
    @Override
    public boolean declararVariable(String nombre, String tipo, int dimensiones, Integer tamano) {
        if (!agregar(nombre, new SimboloBase(nombre, tipo, dimensiones, tamano))) return false;
        variablesPorScope.computeIfAbsent(scopeActual(), k -> new LinkedHashMap<>())
                .put(nombre, new SimboloVariableZ(nombre, tipo, dimensiones, tamano));
        String detalle = dimensiones > 0
                ? dimensiones + " dim." + (tamano != null ? ", tamaño " + tamano : "")
                : null;
        registrar(nombre, dimensiones > 0 ? Categoria.ARREGLO : Categoria.VARIABLE,
                tipo, 0, ambitoActual(), detalle);
        return true;
    }

    @Override
    public boolean declararVariable(String nombre, String tipo) {
        return declararVariable(nombre, tipo, 0, null);
    }

    public Optional<SimboloVariableZ> buscarVariableZ(String nombre) {
        for (Scope s : pila) {
            Map<String, SimboloVariableZ> m = variablesPorScope.get(s);
            if (m != null && m.containsKey(nombre)) return Optional.of(m.get(nombre));
        }
        return Optional.empty();
    }

    public boolean existeVariableLocal(String nombre) {
        return buscarVariableZ(nombre).isPresent();
    }

    public Optional<SimboloVariableZ> buscarVariable(String nombre) {
        Optional<SimboloVariableZ> local = buscarVariableZ(nombre);
        if (local.isPresent()) return local;
        return buscarAtributoEn(nombreClase, nombre)
                .map(a -> new SimboloVariableZ(a.nombre(), a.tipo(), a.dimensiones(), null));
    }

    // CLASE
    public void declararClase(String nombre, String superclase, Visibilidad visibilidad) {
        this.nombreClase = nombre;
        this.superclase = superclase;
        this.visibilidadClase = visibilidad;
        registrar(nombre, Categoria.CLASE, nombre, 0, AMBITO_GLOBAL,
                visibilidad + (superclase != null ? ", extiende " + superclase : ""));
    }

    public String getNombreClase() { return nombreClase; }
    public String getSuperclase() { return superclase; }
    public Visibilidad getVisibilidadClase() { return visibilidadClase; }

    // ATRIBUTOS
    public boolean declararAtributo(String nombre, String tipo, int dimensiones, Visibilidad visibilidad) {
        if (atributos.containsKey(nombre)) return false;
        atributos.put(nombre, new SimboloAtributo(nombre, tipo, dimensiones, visibilidad, nombreClase));
        registrar(nombre, dimensiones > 0 ? Categoria.ARREGLO : Categoria.ATRIBUTO, tipo, 0, AMBITO_CLASE,
                visibilidad + (dimensiones > 0 ? ", " + dimensiones + " dim." : ""));
        return true;
    }

    public Optional<SimboloAtributo> buscarAtributo(String nombre) {
        return Optional.ofNullable(atributos.get(nombre));
    }

    // CONSTRUCTORES
    public boolean declararConstructor(String nombre, List<Parametro> parametros, Visibilidad visibilidad) {
        List<Firma> firmas = constructores.computeIfAbsent(nombre, k -> new ArrayList<>());
        Firma nueva = new Firma(nombre, parametros, null, visibilidad, false, nombreClase);
        if (existeFirmaIdentica(firmas, nueva)) return false;
        firmas.add(nueva);
        registrar(nombre, Categoria.CONSTRUCTOR, null, parametros.size(), AMBITO_CLASE,
                visibilidad + " (" + String.join(", ", nueva.tiposParametros()) + ")");
        return true;
    }

    public List<Firma> getConstructores(String nombre) {
        return constructores.getOrDefault(nombre, List.of());
    }

    // METODOS
    public boolean declararMetodo(String nombre, List<Parametro> parametros, String tipoRetorno,
                                  Visibilidad visibilidad, boolean esOverride) {
        List<Firma> firmas = metodos.computeIfAbsent(nombre, k -> new ArrayList<>());
        Firma nueva = new Firma(nombre, parametros, tipoRetorno, visibilidad, esOverride, nombreClase);
        if (existeFirmaIdentica(firmas, nueva)) return false;
        firmas.add(nueva);
        registrar(nombre, Categoria.METODO, tipoRetorno, parametros.size(), AMBITO_CLASE,
                visibilidad + (esOverride ? ", @Override" : "")
                        + " (" + String.join(", ", nueva.tiposParametros()) + ")");
        return true;
    }

    public List<Firma> getMetodos(String nombre) {
        return metodos.getOrDefault(nombre, List.of());
    }

    private boolean existeFirmaIdentica(List<Firma> firmas, Firma candidata) {
        for (Firma f : firmas) {
            if (f.tiposParametros().equals(candidata.tiposParametros())) return true;
        }
        return false;
    }

    // CLASES EXTERNAS
    public void registrarClaseExterna(DefinicionClaseExterna def) {
        clasesExternas.put(def.nombre(), def);
    }

    public Optional<DefinicionClaseExterna> buscarClaseExterna(String nombre) {
        return Optional.ofNullable(clasesExternas.get(nombre));
    }

    public boolean esClaseConocida(String nombre) {
        if (nombre == null) return false;
        return nombre.equals(nombreClase) || clasesExternas.containsKey(nombre);
    }

    // HERENCIA
    private String superclaseDe(String clase) {
        if (clase.equals(nombreClase)) return superclase;
        return buscarClaseExterna(clase).map(DefinicionClaseExterna::superclase).orElse(null);
    }

    public List<String> cadenaDe(String clase) { return jerarquia.cadena(clase); }

    public boolean esSubtipo(String sub, String sup) { return jerarquia.esSubtipo(sub, sup); }

    public boolean tieneHerenciaCircular(String clase) { return jerarquia.tieneCiclo(clase); }

    private Map<String, SimboloAtributo> atributosDe(String clase) {
        if (clase.equals(nombreClase)) return atributos;
        return buscarClaseExterna(clase).map(DefinicionClaseExterna::atributos).orElse(Map.of());
    }

    private Map<String, List<Firma>> metodosDe(String clase) {
        if (clase.equals(nombreClase)) return metodos;
        return buscarClaseExterna(clase).map(DefinicionClaseExterna::metodos).orElse(Map.of());
    }

    public Optional<SimboloAtributo> buscarAtributoEn(String clase, String atributo) {
        for (String c : jerarquia.cadena(clase)) {
            SimboloAtributo a = atributosDe(c).get(atributo);
            if (a != null) return Optional.of(a);
        }
        return Optional.empty();
    }

    public List<Firma> getMetodosDe(String clase, String nombreMetodo) {
        List<Firma> resultado = new ArrayList<>();
        for (String c : jerarquia.cadena(clase)) {
            for (Firma f : metodosDe(c).getOrDefault(nombreMetodo, List.of())) {
                if (!existeFirmaIdentica(resultado, f)) resultado.add(f);
            }
        }
        return resultado;
    }

    public Optional<Firma> buscarMetodoSobrescrito(String clase, String nombreMetodo, List<String> tiposParametros) {
        List<String> cadena = jerarquia.cadena(clase);
        for (int i = 1; i < cadena.size(); i++) {
            for (Firma f : metodosDe(cadena.get(i)).getOrDefault(nombreMetodo, List.of())) {
                if (f.visibilidad() != Visibilidad.PRIVADO && f.tiposParametros().equals(tiposParametros)) {
                    return Optional.of(f);
                }
            }
        }
        return Optional.empty();
    }

    public List<Firma> getConstructoresDe(String clase) {
        if (clase == null || !esClaseConocida(clase)) return List.of();
        List<Firma> declarados;
        if (clase.equals(nombreClase)) {
            declarados = getConstructores(clase);
        } else {
            declarados = clasesExternas.get(clase).constructores().getOrDefault(clase, List.of());
        }
        if (!declarados.isEmpty()) return declarados;
        return List.of(new Firma(clase, List.of(), null, Visibilidad.PUBLICO, false, clase));
    }

    public List<Firma> getMetodosEnPadre(String clase, String nombreMetodo) {
        List<Firma> resultado = new ArrayList<>();
        List<String> cadena = jerarquia.cadena(clase);
        for (int i = 1; i < cadena.size(); i++) {
            for (Firma f : metodosDe(cadena.get(i)).getOrDefault(nombreMetodo, List.of())) {
                if (!existeFirmaIdentica(resultado, f)) resultado.add(f);
            }
        }
        return resultado;
    }

    public Optional<Firma> buscarConstructorEnPadre(String clase, List<String> tiposArgumentos) {
        String padre = superclaseDe(clase);
        if (padre == null || !esClaseConocida(padre)) return Optional.empty();
        for (Firma f : getConstructoresDe(padre)) {
            if (f.tiposParametros().equals(tiposArgumentos)) return Optional.of(f);
        }
        return Optional.empty();
    }

    /** Paquete de la clase actual o de una externa; "" si no se conoce. */
    public String paqueteDe(String clase) {
        if (clase == null) return "";
        if (clase.equals(nombreClase)) return paquete;
        return buscarClaseExterna(clase).map(DefinicionClaseExterna::paquete).orElse("");
    }

    public boolean declararVariableSinRegistro(String nombre, String tipo) {
        if (!agregar(nombre, new SimboloBase(nombre, tipo, 0, null))) return false;
        variablesPorScope.computeIfAbsent(scopeActual(), k -> new LinkedHashMap<>())
                .put(nombre, new SimboloVariableZ(nombre, tipo, 0, null));
        return true;
    }

    public void setPaquete(String paquete) { this.paquete = paquete == null ? "" : paquete; }
    public String getPaquete() { return paquete; }
}