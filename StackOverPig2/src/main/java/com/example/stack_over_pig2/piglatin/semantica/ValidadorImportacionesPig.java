package com.example.stack_over_pig2.piglatin.semantica;

import com.example.stack_over_pig2.Y.ast.nodos.*;
import com.example.stack_over_pig2.Y.semantica.error.ErrorPosicional;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.service.ResultadoCompilacionY;
import com.example.stack_over_pig2.Y.service.ServicioCompilacionY;
import com.example.stack_over_pig2.comun.ErrorArchivo;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoImportacionP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.*;
import com.example.stack_over_pig2.piglatin.semantica.tabla_tipos.TablaTiposPig;
import com.example.stack_over_pig2.zetariano.ast.nodos.*;
import com.example.stack_over_pig2.zetariano.semantica.UbicacionArchivoZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.DefinicionClaseExterna;
import com.example.stack_over_pig2.zetariano.service.CargadorClasesZ;
import com.example.stack_over_pig2.zetariano.service.ResultadoCompilacionZ;
import com.example.stack_over_pig2.zetariano.service.ServicioCompilacionZ;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ValidadorImportacionesPig {

    private final TablaSimbolosPig tabla;
    private final TablaTiposPig tipos;
    private final List<ErrorSemantico> errores;
    private final Path carpetaRaiz;
    private final Map<String, Path> archivoDeClaseZ = new LinkedHashMap<>();
    private final List<NodoClaseZ> clasesImportadas = new ArrayList<>();
    private final List<NodoProgramaY.Programa> programasY = new ArrayList<>();
    private final List<ErrorArchivo> erroresImportados = new ArrayList<>();
    private final Set<String> reportados = new HashSet<>();


    public ValidadorImportacionesPig(TablaSimbolosPig tabla, TablaTiposPig tipos,
                                     List<ErrorSemantico> errores, Path carpetaRaiz) {
        this.tabla = tabla;
        this.tipos = tipos;
        this.errores = errores;
        this.carpetaRaiz = carpetaRaiz;
    }

    /** Devuelve true si todas las importaciones se cargaron. */
    public boolean procesarImportaciones(List<NodoImportacionP> importaciones) {
        boolean todasOk = true;
        for (NodoImportacionP imp : importaciones) {
            if (!procesarImportacion(imp)) todasOk = false;
        }
        cargarAncestrosZ();
        return todasOk;
    }

    private boolean procesarImportacion(NodoImportacionP imp) {
        String ruta = imp.ruta();
        if (ruta.endsWith(".y")) return importarY(ruta, imp);
        if (ruta.endsWith(".z")) return importarZ(ruta, imp);
        errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Importación inválida",
                "La ruta '" + ruta + "' no termina en '.y' ni en '.z'"));
        return false;
    }

    // IMPORTAR .y
    private boolean importarY(String ruta, NodoImportacionP imp) {
        String contenido = leerContenidoDeImport(imp);
        if (contenido == null) return false;

        ResultadoCompilacionY resultado = new ServicioCompilacionY().analizar(contenido);
        reportar(carpetaRaiz.resolve(convertirRuta(ruta)), resultado.getErroresLexicos(),
                resultado.getErroresSintacticos(), resultado.getErroresSemanticos(),
                resultado.getMensajesInternos());
        if (resultado.getPrograma() == null) return false;
        programasY.add(resultado.getPrograma());

        tabla.posicion(imp.linea(), imp.columna());   // las entradas importadas llevan la línea del import

        List<String[]> arreglosPendientes = new ArrayList<>();
        for (NodoEstructura est : resultado.getPrograma().estructuras()) {
            NodoEstructura.Estructura e = (NodoEstructura.Estructura) est;

            if (tabla.buscarClase(e.nombre()).isPresent()) {
                errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Nombre en conflicto",
                        "La estructura '" + e.nombre() + "' del archivo importado '" + ruta
                                + "' entra en conflicto con una clase ya importada con el mismo nombre"));
                return false;
            }
            if (tabla.buscarEstructura(e.nombre()).isPresent()) {
                errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Declaración duplicada",
                        "La estructura '" + e.nombre() + "' ya fue declarada por otro archivo importado"));
                return false;
            }

            Map<String, String> atributos = new LinkedHashMap<>();
            Map<String, Integer> dimensiones = new LinkedHashMap<>();
            Map<String, Integer> tamanos = new LinkedHashMap<>();
            for (NodoAtributo a : e.atributos()) {
                NodoAtributo.Atributo at = (NodoAtributo.Atributo) a;
                String tipo = tipoYaPig(at.tipoPrimitivo() != null ? at.tipoPrimitivo() : at.tipoEstructura());
                atributos.put(at.nombre(), tipo);
                int dim = at.tamanoArreglo() > 0 ? 1 : 0;
                dimensiones.put(at.nombre(), dim);
                if (dim > 0) arreglosPendientes.add(new String[]{tipo});
                tamanos.put(at.nombre(), Math.max(at.tamanoArreglo(), 0));
            }
            if (tabla.declararEstructura(e.nombre(), atributos, dimensiones, tamanos)) {
                tipos.declararEstructuraImportada(e.nombre());
            }
        }
        // los arreglos van después de registrar las estructuras (un atributo puede ser arreglo de otra)
        for (String[] a : arreglosPendientes) tipos.obtenerOCrearArreglo(a[0], 1);

        for (NodoFuncion f : resultado.getPrograma().funciones()) {
            NodoFuncion.Funcion fn = (NodoFuncion.Funcion) f;
            List<Parametro> params = new ArrayList<>();
            for (NodoParametro p : fn.parametros()) {
                NodoParametro.Parametro param = (NodoParametro.Parametro) p;
                String tipo = param.tipoPrimitivo() != null ? param.tipoPrimitivo() : param.tipoEstructura();
                params.add(new Parametro(param.nombre(), tipoYaPig(tipo), param.esArreglo() ? 1 : 0));
            }
            tabla.declararFuncion(fn.nombre(), params, tipoYaPig(fn.tipoRetorno()));
        }
        // PENDIENTE: aEstructurasC / aFuncionesC y programasYImportados
        return true;
    }

    public List<NodoProgramaY.Programa> getProgramasY() { return programasY; }

    public List<ErrorArchivo> getErrores() { return erroresImportados; }

    // IMPORTAR .z
    private boolean importarZ(String ruta, NodoImportacionP imp) {
        Path archivo = carpetaRaiz.resolve(convertirRuta(ruta));
        String contenido = leerContenidoDeImport(imp);
        if (contenido == null) return false;

        ResultadoCompilacionZ resultado = new ServicioCompilacionZ()
                .analizar(contenido, Map.of(), new UbicacionArchivoZ(archivo, carpetaRaiz));
        reportar(archivo, resultado.getErroresLexicos(), resultado.getErroresSintacticos(),
                resultado.getErroresSemanticos(), resultado.getMensajesInternos());
        if (resultado.getPrograma() == null) return false;

        NodoClaseZ clase = resultado.getPrograma().clase();
        if (tabla.buscarEstructura(clase.nombre()).isPresent()) {
            errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Nombre en conflicto",
                    "La clase '" + clase.nombre() + "' del archivo importado '" + ruta
                            + "' entra en conflicto con una estructura ya importada con el mismo nombre"));
            return false;
        }
        if (tabla.buscarClase(clase.nombre()).isPresent()) {
            errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Declaración duplicada",
                    "La clase '" + clase.nombre() + "' ya fue declarada por otro archivo importado"));
            return false;
        }

        tabla.posicion(imp.linea(), imp.columna());
        registrarClaseZ(clase);
        archivoDeClaseZ.put(clase.nombre(), archivo);
        return true;
    }

    public List<NodoClaseZ> getClasesZ() { return clasesImportadas; }

    /** Convierte la clase .z en DefinicionClase, la registra en símbolos y la agrega a tipos. */
    private void registrarClaseZ(NodoClaseZ clase) {
        Map<String, AtributoClase> atributos = new LinkedHashMap<>();
        for (NodoAtributoZ a : clase.atributos()) {
            atributos.put(a.nombre(), new AtributoClase(a.nombre(), tipoZaPig(a.tipo()), a.dimensiones()));
        }
        List<Firma> constructores = new ArrayList<>();
        for (NodoConstructor c : clase.constructores()) {
            constructores.add(new Firma(c.nombre(), parametrosPig(c.parametros()), null));
        }
        List<Firma> metodos = new ArrayList<>();
        for (NodoMetodo m : clase.metodos()) {
            metodos.add(new Firma(m.nombre(), parametrosPig(m.parametros()), tipoZaPig(m.tipoRetorno())));
        }

        boolean ok = tabla.declararClase(new DefinicionClase(
                clase.nombre(), clase.superClase(), atributos, constructores, metodos));
        if (ok) {
            tipos.declararClaseImportada(clase.nombre(), clase.superClase());
            clasesImportadas.add(clase);
        }
    }

    private List<Parametro> parametrosPig(List<NodoParametroZ> nodos) {
        List<Parametro> params = new ArrayList<>();
        for (NodoParametroZ p : nodos) params.add(new Parametro(p.nombre(), tipoZaPig(p.tipo()), 0));
        return params;
    }

    /** Carga las superclases de cada clase .z importada (hacia arriba), aunque el .pig no las importe. */
    private void cargarAncestrosZ() {
        ServicioCompilacionZ servicioZ = new ServicioCompilacionZ();
        for (int i = 0; i < clasesImportadas.size(); i++) {   // la lista crece mientras se recorre
            NodoClaseZ hija = clasesImportadas.get(i);
            String padre = hija.superClase();
            if (padre == null || tabla.buscarClase(padre).isPresent()) continue;

            Path archivoHija = archivoDeClaseZ.get(hija.nombre());
            if (archivoHija == null) continue;
            Path archivoPadre = archivoHija.getParent().resolve(padre + ".z").normalize();
            if (!Files.isRegularFile(archivoPadre)) continue;

            try {
                ResultadoCompilacionZ r = servicioZ.analizar(Files.readString(archivoPadre), Map.of(),
                        new UbicacionArchivoZ(archivoPadre, carpetaRaiz));
                reportar(archivoPadre, r.getErroresLexicos(), r.getErroresSintacticos(),
                        r.getErroresSemanticos(), r.getMensajesInternos());
                if (r.getPrograma() == null) continue;
                NodoClaseZ clasePadre = r.getPrograma().clase();
                if (!clasePadre.nombre().equals(padre)) continue;
                archivoDeClaseZ.put(padre, archivoPadre);
                registrarClaseZ(clasePadre);
            } catch (IOException e) {
                // si no se puede leer, el análisis semántico ya reportó la superclase
            }
        }
    }

    // HELPERS

    private String nombreDe(Path archivo) {
        return carpetaRaiz.toAbsolutePath().normalize()
                .relativize(archivo.toAbsolutePath().normalize()).toString();
    }

    private void reportar(Path ruta, List<ErrorPosicional> lexicos, List<ErrorPosicional> sintacticos,
                          List<ErrorSemantico> semanticos, List<String> internos) {
        String archivo = nombreDe(ruta);
        if (!reportados.add(archivo)) return;
        lexicos.forEach(e -> erroresImportados.add(new ErrorArchivo(
                archivo, "Léxico", e.getLinea(), e.getColumna(), e.getMensaje())));
        sintacticos.forEach(e -> erroresImportados.add(new ErrorArchivo(
                archivo, "Sintáctico", e.getLinea(), e.getColumna(), e.getMensaje())));
        semanticos.forEach(e -> erroresImportados.add(new ErrorArchivo(
                archivo, "Semántico", e.linea(), e.columna(), e.categoria() + ": " + e.mensaje())));
        internos.forEach(m -> erroresImportados.add(new ErrorArchivo(archivo, "Interno", -1, -1, m)));
    }

    private String leerContenidoDeImport(NodoImportacionP imp) {
        Path archivo = carpetaRaiz.resolve(convertirRuta(imp.ruta()));
        if (!Files.exists(archivo)) {
            errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Archivo no encontrado",
                    "No se encontró el archivo '" + imp.ruta() + "' en '" + archivo.toAbsolutePath() + "'"));
            return null;
        }
        try {
            return Files.readString(archivo);
        } catch (IOException e) {
            errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Error al leer archivo",
                    "No se pudo leer '" + archivo.toAbsolutePath() + "': " + e.getMessage()));
            return null;
        }
    }

    /** 'carpeta.Archivo.y' -> 'carpeta/Archivo.y' (el último punto es la extensión). */
    private String convertirRuta(String ruta) {
        int ultimoPunto = ruta.lastIndexOf('.');
        if (ultimoPunto < 0) return ruta;
        return ruta.substring(0, ultimoPunto).replace(".", "/") + ruta.substring(ultimoPunto);
    }

    private static String tipoZaPig(String tipoZ) {
        if (tipoZ == null) return null;
        return switch (tipoZ) {
            case "int" -> "numerus";
            case "double" -> "decimalis";
            case "char" -> "littera";
            case "String" -> "textum";
            case "boolean" -> "bool";
            default -> tipoZ;
        };
    }

    private static String tipoYaPig(String tipoY) {
        if (tipoY == null) return null;
        return switch (tipoY) {
            case "entero" -> "numerus";
            case "flotante" -> "decimalis";
            case "caracter" -> "littera";
            case "cadena" -> "textum";
            case "bool" -> "bool";
            default -> tipoY;
        };
    }
}