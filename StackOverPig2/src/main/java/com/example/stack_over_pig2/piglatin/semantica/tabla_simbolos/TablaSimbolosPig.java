package com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos;

import com.example.stack_over_pig2.comun.semantica.Categoria;
import com.example.stack_over_pig2.comun.semantica.SimboloBase;
import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.JerarquiaClases;

import java.util.*;

public class TablaSimbolosPig extends TablaSimboloBase {

    private final Map<String, DefinicionEstructura> estructuras = new LinkedHashMap<>();
    private final Map<String, DefinicionFuncion> funciones = new LinkedHashMap<>();
    private final Map<String, DefinicionClase> clases = new LinkedHashMap<>();
    private final JerarquiaClases jerarquia = new JerarquiaClases(this::superclaseDe);

    // Detalle de variables POR SCOPE (IdentityHashMap: no depende de equals/hashCode de Scope)
    private final Map<Scope, Map<String, SimboloVariablePig>> variablesPorScope = new IdentityHashMap<>();

    private int siguienteOffset = 16;
    private final Map<String, Integer> offsetsTemporales = new LinkedHashMap<>();

    public TablaSimbolosPig() {
        super();
    }

    // VARIABLES
    public boolean declararVariable(String nombre, String tipo, int dimensiones,
                                    Integer tamano, boolean esEstructura,
                                    boolean esObjeto, String tipoOriginal) {
        return declararVariable(nombre, tipo, dimensiones, tamano, esEstructura, esObjeto, tipoOriginal, 0);
    }

    public boolean declararVariable(String nombre, String tipo, int dimensiones,
                                    Integer tamano, boolean esEstructura,
                                    boolean esObjeto, String tipoOriginal, int offset) {
        if (!agregar(nombre, new SimboloBase(nombre, tipo, dimensiones, tamano))) return false;
        variablesPorScope.computeIfAbsent(scopeActual(), k -> new LinkedHashMap<>())
                .put(nombre, new SimboloVariablePig(nombre, tipo, dimensiones,
                        tamano, esEstructura, esObjeto, tipoOriginal, offset));

        Categoria cat = esObjeto ? Categoria.OBJETO_VAR
                : esEstructura ? Categoria.ESTRUCTURA_VAR
                : dimensiones > 0 ? Categoria.ARREGLO : Categoria.VARIABLE;

        List<String> partes = new ArrayList<>();
        if (dimensiones > 0) partes.add(dimensiones + " dim." + (tamano != null ? ", tamaño " + tamano : ""));
        if (tipoOriginal != null && !tipoOriginal.equals(tipo)) partes.add("declarado como " + tipoOriginal);
        registrar(nombre, cat, tipo, 0, ambitoActual(), partes.isEmpty() ? null : String.join("; ", partes));
        return true;
    }

    /** Busca desde el scope actual hacia arriba. */
    public Optional<SimboloVariablePig> buscarVariablePig(String nombre) {
        for (Scope s : pila) {
            Map<String, SimboloVariablePig> m = variablesPorScope.get(s);
            if (m != null && m.containsKey(nombre)) return Optional.of(m.get(nombre));
        }
        return Optional.empty();
    }

    /** Nombre que usan los validadores. */
    public Optional<SimboloVariablePig> buscarVariable(String nombre) {
        return buscarVariablePig(nombre);
    }

    // ESTRUCTURAS importadas de .y
    public boolean declararEstructura(String nombre, Map<String, String> atributos,
                                      Map<String, Integer> dimensiones, Map<String, Integer> tamanos) {
        if (nombreEnUso(nombre)) return false;
        estructuras.put(nombre, new DefinicionEstructura(nombre, atributos, dimensiones, tamanos));
        registrar(nombre, Categoria.ESTRUCTURA_DEF, "estructura", atributos.size(),
                AMBITO_IMPORTADO, 1, null);
        return true;
    }

    public boolean declararEstructura(String nombre, Map<String, String> atributos,
                                      Map<String, Integer> dimensiones) {
        return declararEstructura(nombre, atributos, dimensiones, Map.of());
    }

    public Optional<DefinicionEstructura> buscarEstructura(String nombre) {
        return Optional.ofNullable(estructuras.get(nombre));
    }

    // FUNCIONES importadas de .y
    public boolean declararFuncion(String nombre, List<Parametro> parametros, String tipoRetorno) {
        if (funciones.containsKey(nombre)) return false;
        funciones.put(nombre, new DefinicionFuncion(nombre, parametros, tipoRetorno));
        registrar(nombre, Categoria.FUNCION, tipoRetorno, parametros.size(),
                AMBITO_IMPORTADO, 1, null);
        return true;
    }

    public Optional<DefinicionFuncion> buscarFuncion(String nombre) {
        return Optional.ofNullable(funciones.get(nombre));
    }

    // CLASES importadas de .z
    public boolean declararClase(DefinicionClase clase) {
        if (nombreEnUso(clase.nombre())) return false;
        clases.put(clase.nombre(), clase);
        registrar(clase.nombre(), Categoria.CLASE, "clase", clase.metodos().size(),
                AMBITO_IMPORTADO, 1,
                clase.superclase() != null ? "extiende " + clase.superclase() : null);
        return true;
    }

    public Optional<DefinicionClase> buscarClase(String nombre) {
        return Optional.ofNullable(clases.get(nombre));
    }

    // HERENCIA
    private String superclaseDe(String clase) {
        DefinicionClase def = clases.get(clase);
        return def != null ? def.superclase() : null;
    }

    public boolean esSubtipo(String sub, String sup) {
        return jerarquia.esSubtipo(sub, sup);
    }

    public List<String> cadenaDe(String clase) {
        return jerarquia.cadena(clase);
    }

    // CONSULTAS
    public boolean esSimboloImportado(String nombre) {
        return estructuras.containsKey(nombre) || funciones.containsKey(nombre) || clases.containsKey(nombre);
    }

    public Map<String, DefinicionEstructura> getEstructuras() {
        return Collections.unmodifiableMap(estructuras);
    }

    public Map<String, DefinicionFuncion> getFunciones() {
        return Collections.unmodifiableMap(funciones);
    }

    public Map<String, DefinicionClase> getClases() {
        return Collections.unmodifiableMap(clases);
    }

    public boolean nombreEnUso(String nombre) {
        return estructuras.containsKey(nombre) || clases.containsKey(nombre);
    }

    // OFFSETS DE MEMORIA
    /** Offset (fp-relativo) de una variable escalar. */
    public int asignarOffsetVariable(String nombre) {
        int offset = -siguienteOffset;
        siguienteOffset += 8; // RV64: 8 bytes por slot
        actualizarOffsetVariable(nombre, offset);
        return offset;
    }

    /** Offset de un arreglo de 'tamano' elementos. */
    public int asignarOffsetVariableConTamano(String nombre, int tamano) {
        int offset = -(siguienteOffset + 8 * (tamano - 1));
        siguienteOffset += 8 * tamano;
        actualizarOffsetVariable(nombre, offset);
        return offset;
    }

    /** Offset de un struct de 'numCampos' campos (8 bytes cada uno). */
    public int asignarOffsetStruct(String nombre, int numCampos) {
        int n = Math.max(numCampos, 1);
        int offset = -(siguienteOffset + 8 * (n - 1));   // campo 0 en la dirección más baja
        siguienteOffset += 8 * n;
        actualizarOffsetVariable(nombre, offset);
        return offset;
    }

    public int asignarOffsetTemporal(int idTemporal) {
        String key = "t" + idTemporal;
        Integer existente = offsetsTemporales.get(key);
        if (existente != null) return existente;
        int offset = -siguienteOffset;
        siguienteOffset += 8;
        offsetsTemporales.put(key, offset);
        return offset;
    }

    public int getSiguienteOffset() {
        return siguienteOffset;
    }

    public int getOffsetTemporal(int idTemporal) {
        Integer offset = offsetsTemporales.get("t" + idTemporal);
        return offset != null ? offset : 0;
    }

    /** Actualiza el offset de la variable visible con ese nombre (sube por los scopes). */
    public void actualizarOffsetVariable(String nombre, int offset) {
        for (Scope s : pila) {
            Map<String, SimboloVariablePig> m = variablesPorScope.get(s);
            if (m != null && m.containsKey(nombre)) {
                SimboloVariablePig v = m.get(nombre);
                m.put(nombre, new SimboloVariablePig(v.nombre(), v.tipo(), v.dimensiones(),
                        v.tamanoConocido(), v.esEstructura(), v.esObjeto(), v.tipoOriginal(), offset));
                return;
            }
        }
    }
}