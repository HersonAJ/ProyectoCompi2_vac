package com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos;

import com.example.stack_over_pig2.comun.semantica.Categoria;
import com.example.stack_over_pig2.comun.semantica.EntradaSimbolo;
import com.example.stack_over_pig2.comun.semantica.SimboloBase;
import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.JerarquiaClases;

import java.util.*;

public class TablaSimbolosPig extends TablaSimboloBase {


    private final Map<String, DefinicionEstructura> estructuras = new LinkedHashMap<>();
    private final Map<String, DefinicionFuncion> funciones = new LinkedHashMap<>();
    private final Map<String, DefinicionClase> clases = new LinkedHashMap<>();
    private final JerarquiaClases jerarquia = new JerarquiaClases(this::superclaseDe);

    private int siguienteOffset = 16;
    private final Map<String, Integer> offsetsTemporales = new LinkedHashMap<>();

    public TablaSimbolosPig() {
        super();
    }

    // Variables con detalle Pig
    private final Map<String, SimboloVariablePig> detalleVariables = new LinkedHashMap<>();

    public boolean declararVariable(String nombre, String tipo, int dimensiones,
                                    Integer tamano, boolean esEstructura,
                                    boolean esObjeto, String tipoOriginal, int offset) {
        if (!agregar(nombre, new SimboloBase(nombre, tipo, dimensiones, tamano))) return false;
        detalleVariables.put(nombre, new SimboloVariablePig(nombre, tipo, dimensiones,
                tamano, esEstructura, esObjeto, tipoOriginal, offset));
        Categoria cat = esObjeto ? Categoria.OBJETO_VAR
                : esEstructura ? Categoria.ESTRUCTURA_VAR
                : dimensiones > 0 ? Categoria.ARREGLO : Categoria.VARIABLE;
        registrar(nombre, cat, tipo, 0, ambitoActual());
        return true;
    }

    public Optional<SimboloVariablePig> buscarVariablePig(String nombre) {
        return Optional.ofNullable(detalleVariables.get(nombre));
    }

    //estructuras importadas de .y
    public boolean declararEstructura(String nombre, Map<String, String> atributos,
                                      Map<String, Integer> dimensiones) {
        if (nombreEnUso(nombre)) return false;
        estructuras.put(nombre, new DefinicionEstructura(nombre, atributos, dimensiones));
        registrar(nombre, Categoria.ESTRUCTURA_DEF, "estructura", atributos.size(),
                AMBITO_IMPORTADO, 1, null);
        return true;
    }

    public Optional<DefinicionEstructura> buscarEstructura(String nombre) {
        return Optional.ofNullable(estructuras.get(nombre));
    }

    //Funciones importadas de .y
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

    //Clases importadas de .z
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

    /** Superclase de una clase importada; null si no hereda de nadie o no se conoce. */
    private String superclaseDe(String clase) {
        DefinicionClase def = clases.get(clase);
        return def != null ? def.superclase() : null;
    }

    /** true si 'sub' es 'sup' o hereda de ella (directa o indirectamente). */
    public boolean esSubtipo(String sub, String sup) {
        return jerarquia.esSubtipo(sub, sup);
    }

    /** La clase y sus ancestros, de la más derivada a la raíz. */
    public List<String> cadenaDe(String clase) {
        return jerarquia.cadena(clase);
    }

    //Consultas

    //devuelve tru si el nombre corresponde a algun simbolo importado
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

    // Devuelve true si el nombre ya está en uso por una estructura o una clase
    public boolean nombreEnUso(String nombre) {
        return estructuras.containsKey(nombre) || clases.containsKey(nombre);
    }

    // OFFSETS DE MEMORIA

    /** Asigna un offset (fp-relativo) a una variable escalar y lo devuelve. */
    public int asignarOffsetVariable(String nombre) {
        int offset = -siguienteOffset;
        siguienteOffset += 8; // RV64: 8 bytes por slot
        actualizarOffsetVariable(nombre, offset);
        return offset;
    }

    /** Asigna un offset (fp-relativo) a un arreglo de 'tamano' elementos. */
    public int asignarOffsetVariableConTamano(String nombre, int tamano) {
        int offset = -(siguienteOffset + 8 * (tamano - 1));
        siguienteOffset += 8 * tamano;
        actualizarOffsetVariable(nombre, offset);
        return offset;
    }

    /** Asigna un offset (fp-relativo) a un temporal. */
    public int asignarOffsetTemporal(int idTemporal) {
        String key = "t" + idTemporal;
        Integer existente = offsetsTemporales.get(key);
        if (existente != null) return existente;
        int offset = -siguienteOffset;
        siguienteOffset += 8;
        offsetsTemporales.put(key, offset);
        return offset;
    }

    /** Tamaño total del marco (antes de redondear a múltiplo de 16). */
    public int getSiguienteOffset() {
        return siguienteOffset;
    }

    public int getOffsetTemporal(int idTemporal) {
        Integer offset = offsetsTemporales.get("t" + idTemporal);
        return offset != null ? offset : 0;
    }

    public void actualizarOffsetVariable(String nombre, int offset) {
        SimboloVariablePig v = detalleVariables.get(nombre);
        if (v != null) {
            detalleVariables.put(nombre, new SimboloVariablePig(v.nombre(), v.tipo(), v.dimensiones(),
                    v.tamanoConocido(), v.esEstructura(), v.esObjeto(), v.tipoOriginal(), offset));
        }
    }
}
