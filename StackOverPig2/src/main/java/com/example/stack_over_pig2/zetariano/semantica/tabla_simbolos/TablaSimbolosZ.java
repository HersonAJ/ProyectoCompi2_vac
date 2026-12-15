package com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos;

import com.example.stack_over_pig2.comun.semantica.Categoria;
import com.example.stack_over_pig2.comun.semantica.EntradaSimbolo;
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

    private final JerarquiaClases jerarquia = new JerarquiaClases(this::superclaseDe);

    public TablaSimbolosZ() {
        super();
    }

    //variables locales con detalle
    private final Map<String, SimboloVariableZ> detalleVariables = new LinkedHashMap<>();

    @Override
    public boolean declararVariable(String nombre, String tipo, int dimensiones, Integer tamano) {
        if (!agregar(nombre, new SimboloBase(nombre, tipo, dimensiones, tamano))) return false;
        detalleVariables.put(nombre, new SimboloVariableZ(nombre, tipo, dimensiones, tamano));
        registrar(nombre, dimensiones > 0 ? Categoria.ARREGLO : Categoria.VARIABLE,
                tipo, 0, ambitoActual());
        return true;
    }

    @Override
    public boolean declararVariable(String nombre, String tipo) {
        return declararVariable(nombre, tipo, 0, null);
    }

    public Optional<SimboloVariableZ> buscarVariableZ(String nombre) {
        return Optional.ofNullable(detalleVariables.get(nombre));
    }

    // clases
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

    /** Devuelve false si ya existe un atributo con ese nombre (no se permite repetir, a diferencia de los metodos). */
    public boolean declararAtributo(String nombre, String tipo, int dimensiones, Visibilidad visibilidad) {
        if (atributos.containsKey(nombre)) {
            return false;
        }
        atributos.put(nombre, new SimboloAtributo(nombre, tipo, dimensiones, visibilidad, nombreClase));
        registrar(nombre, Categoria.ATRIBUTO, tipo, 0, AMBITO_CLASE,
                visibilidad + (dimensiones > 0 ? ", " + dimensiones + " dim." : ""));
        return true;
    }

    /** Atributo declarado directamente en la clase actual (no mira los ancestros). */
    public Optional<SimboloAtributo> buscarAtributo(String nombre) {
        return Optional.ofNullable(atributos.get(nombre));
    }

    // CONSTRUCTORES (con sobrecarga)

    /**
     * Devuelve false si ya existe una firma IDENTICA (mismos tipos de parametro en el mismo
     * orden) para este constructor -- eso si es error. Firmas distintas del mismo nombre
     * (sobrecarga real) se permiten y se acumulan en la lista.
     */
    public boolean declararConstructor(String nombre, List<Parametro> parametros, Visibilidad visibilidad) {
        List<Firma> firmas = constructores.computeIfAbsent(nombre, k -> new ArrayList<>());
        Firma nueva = new Firma(nombre, parametros, null, visibilidad, false, nombreClase);
        if (existeFirmaIdentica(firmas, nueva)) {
            return false;
        }
        firmas.add(nueva);
        registrar(nombre, Categoria.CONSTRUCTOR, null, parametros.size(), AMBITO_CLASE,
                visibilidad + " (" + String.join(", ", nueva.tiposParametros()) + ")");
        return true;
    }

    public List<Firma> getConstructores(String nombre) {
        return constructores.getOrDefault(nombre, List.of());
    }

    // METODOS (con sobrecarga)
    public boolean declararMetodo(String nombre, List<Parametro> parametros, String tipoRetorno,
                                  Visibilidad visibilidad, boolean esOverride) {
        List<Firma> firmas = metodos.computeIfAbsent(nombre, k -> new ArrayList<>());
        Firma nueva = new Firma(nombre, parametros, tipoRetorno, visibilidad, esOverride, nombreClase);
        if (existeFirmaIdentica(firmas, nueva)) {
            return false;
        }
        firmas.add(nueva);
        registrar(nombre, Categoria.METODO, tipoRetorno, parametros.size(), AMBITO_CLASE,
                visibilidad + (esOverride ? ", @Override" : "")
                        + " (" + String.join(", ", nueva.tiposParametros()) + ")");
        return true;
    }

    /** Metodos con ese nombre declarados directamente en la clase actual (no mira los ancestros). */
    public List<Firma> getMetodos(String nombre) {
        return metodos.getOrDefault(nombre, List.of());
    }

    // HELPERS DE RESOLUCION DE FIRMAS
    private boolean existeFirmaIdentica(List<Firma> firmas, Firma candidata) {
        for (Firma f : firmas) {
            if (f.tiposParametros().equals(candidata.tiposParametros())) {
                return true;
            }
        }
        return false;
    }

    public void registrarClaseExterna(DefinicionClaseExterna def) {
        clasesExternas.put(def.nombre(), def);
    }


    public Optional<DefinicionClaseExterna> buscarClaseExterna(String nombre) {
        return Optional.ofNullable(clasesExternas.get(nombre));
    }

    /** true si 'nombre' es la clase del archivo actual o una clase externa registrada. */
    public boolean esClaseConocida(String nombre) {
        if (nombre == null) return false;
        return nombre.equals(nombreClase) || clasesExternas.containsKey(nombre);
    }


    /** Superclase de una clase (la actual o una externa); null si no hereda de ninguna o no se conoce. */
    private String superclaseDe(String clase) {
        if (clase.equals(nombreClase)) return superclase;
        return buscarClaseExterna(clase).map(DefinicionClaseExterna::superclase).orElse(null);
    }

    /** La clase y sus ancestros, de la mas derivada a la raiz. */
    public List<String> cadenaDe(String clase) {
        return jerarquia.cadena(clase);
    }

    /** true si 'sub' es 'sup' o hereda de ella. */
    public boolean esSubtipo(String sub, String sup) {
        return jerarquia.esSubtipo(sub, sup);
    }

    /** true si la herencia de 'clase' es circular. */
    public boolean tieneHerenciaCircular(String clase) {
        return jerarquia.tieneCiclo(clase);
    }

    private Map<String, SimboloAtributo> atributosDe(String clase) {
        if (clase.equals(nombreClase)) return atributos;
        return buscarClaseExterna(clase).map(DefinicionClaseExterna::atributos).orElse(Map.of());
    }

    private Map<String, List<Firma>> metodosDe(String clase) {
        if (clase.equals(nombreClase)) return metodos;
        return buscarClaseExterna(clase).map(DefinicionClaseExterna::metodos).orElse(Map.of());
    }

    /** Busca un atributo en la clase indicada y, si no esta ahi, en sus ancestros (gana el mas cercano). */
    public Optional<SimboloAtributo> buscarAtributoEn(String clase, String atributo) {
        for (String c : jerarquia.cadena(clase)) {
            SimboloAtributo a = atributosDe(c).get(atributo);
            if (a != null) return Optional.of(a);
        }
        return Optional.empty();
    }

    /**
     * Metodos con ese nombre de la clase y de sus ancestros. Si una clase derivada declara
     * una firma identica a la de su padre, la del padre queda sobrescrita y no se incluye.
     */
    public List<Firma> getMetodosDe(String clase, String nombreMetodo) {
        List<Firma> resultado = new ArrayList<>();
        for (String c : jerarquia.cadena(clase)) {
            for (Firma f : metodosDe(c).getOrDefault(nombreMetodo, List.of())) {
                if (!existeFirmaIdentica(resultado, f)) resultado.add(f);
            }
        }
        return resultado;
    }
    /**
     * El metodo de un ancestro que 'nombreMetodo' (con esos tipos de parametros) de 'clase' sobrescribe.
     * Solo mira los ancestros, nunca la propia clase, e ignora los 'private' (no se heredan).
     */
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

    /**
     * Constructores de una clase (actual o externa). Los constructores no se heredan.
     * Si la clase no declara ninguno, tiene un constructor por defecto implicito, sin parametros
     * (los ejemplos del enunciado, como Animal o Impresora, no declaran constructores).
     */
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

    /** Métodos con ese nombre empezando por la superclase (salta la clase actual). */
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

    /** Busca un constructor del padre que coincida con los tipos de argumentos. */
    public Optional<Firma> buscarConstructorEnPadre(String clase, List<String> tiposArgumentos) {
        String padre = superclaseDe(clase);
        if (padre == null || !esClaseConocida(padre)) return Optional.empty();
        for (Firma f : getConstructoresDe(padre)) {
            if (f.tiposParametros().equals(tiposArgumentos)) return Optional.of(f);
        }
        return Optional.empty();
    }
}
