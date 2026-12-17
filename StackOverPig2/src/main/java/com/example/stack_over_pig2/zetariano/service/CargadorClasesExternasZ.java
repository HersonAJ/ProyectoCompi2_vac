package com.example.stack_over_pig2.zetariano.service;

import com.example.stack_over_pig2.zetariano.ast.nodos.*;
import com.example.stack_over_pig2.zetariano.semantica.UbicacionArchivoZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

/** Carga las clases que el archivo actual puede ver: mismo paquete, imports y superclases. */
public class CargadorClasesExternasZ {

    private final ServicioCompilacionZ servicio;
    private final Path raiz;

    public CargadorClasesExternasZ(ServicioCompilacionZ servicio, Path carpetaRaiz) {
        this.servicio = servicio;
        this.raiz = carpetaRaiz.toAbsolutePath().normalize();
    }

    public Map<String, DefinicionClaseExterna> cargar(NodoProgramaZ programa, UbicacionArchivoZ ub) {
        Map<String, DefinicionClaseExterna> resultado = new LinkedHashMap<>();
        Set<Path> vistos = new HashSet<>();
        Deque<Path> cola = new ArrayDeque<>();

        Path propio = ub.archivo().toAbsolutePath().normalize();
        vistos.add(propio);

        encolarCarpeta(propio.getParent(), cola, vistos);                       // mismo paquete
        for (NodoImportacionZ imp : programa.importaciones()) {
            Path base = raiz.resolve(imp.nombre().replace('.', '/'));
            if (imp.comodin()) encolarCarpeta(base, cola, vistos);
            else encolar(Path.of(base + ".z"), cola, vistos);
        }
        if (programa.clase().superClase() != null) {
            ubicarClase(programa.clase().superClase(), propio.getParent(), programa)
                    .ifPresent(p -> encolar(p, cola, vistos));
        }

        while (!cola.isEmpty()) {
            Path archivo = cola.poll();
            Optional<NodoProgramaZ> prog = leer(archivo);
            if (prog.isEmpty()) continue;

            NodoClaseZ clase = prog.get().clase();
            String paquete = Optional.ofNullable(UbicacionArchivoZ.paqueteDeCarpeta(archivo.getParent(), raiz)).orElse("");
            resultado.putIfAbsent(clase.nombre(), aDefinicion(clase, paquete));

            if (clase.superClase() != null) {
                ubicarClase(clase.superClase(), archivo.getParent(), prog.get()).ifPresent(p -> encolar(p, cola, vistos));
            }
        }
        return resultado;
    }

    private Optional<NodoProgramaZ> leer(Path archivo) {
        try {
            return servicio.parsear(Files.readString(archivo));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    private void encolar(Path archivo, Deque<Path> cola, Set<Path> vistos) {
        Path p = archivo.toAbsolutePath().normalize();
        if (Files.isRegularFile(p) && vistos.add(p)) cola.add(p);
    }

    private void encolarCarpeta(Path carpeta, Deque<Path> cola, Set<Path> vistos) {
        if (carpeta == null || !Files.isDirectory(carpeta)) return;
        try (Stream<Path> s = Files.list(carpeta)) {
            s.filter(p -> p.toString().endsWith(".z")).sorted().forEach(p -> encolar(p, cola, vistos));
        } catch (IOException ignorada) { }
    }

    /** Busca 'Nombre.z' en la carpeta del archivo y luego en sus imports. */
    private Optional<Path> ubicarClase(String nombre, Path carpeta, NodoProgramaZ prog) {
        Path mismo = carpeta.resolve(nombre + ".z");
        if (Files.isRegularFile(mismo)) return Optional.of(mismo);
        for (NodoImportacionZ imp : prog.importaciones()) {
            Path base = raiz.resolve(imp.nombre().replace('.', '/'));
            Path candidato = imp.comodin() ? base.resolve(nombre + ".z")
                    : (imp.nombre().endsWith(nombre) ? Path.of(base + ".z") : null);
            if (candidato != null && Files.isRegularFile(candidato)) return Optional.of(candidato);
        }
        return Optional.empty();
    }

    private DefinicionClaseExterna aDefinicion(NodoClaseZ c, String paquete) {
        Map<String, SimboloAtributo> atributos = new LinkedHashMap<>();
        for (NodoAtributoZ a : c.atributos()) {
            atributos.put(a.nombre(), new SimboloAtributo(a.nombre(), a.tipo(), a.dimensiones(), a.visibilidad(), c.nombre()));
        }
        Map<String, List<Firma>> constructores = new LinkedHashMap<>();
        for (NodoConstructor k : c.constructores()) {
            constructores.computeIfAbsent(k.nombre(), x -> new ArrayList<>())
                    .add(new Firma(k.nombre(), parametros(k.parametros()), null, k.visibilidad(), false, c.nombre()));
        }
        Map<String, List<Firma>> metodos = new LinkedHashMap<>();
        for (NodoMetodo m : c.metodos()) {
            metodos.computeIfAbsent(m.nombre(), x -> new ArrayList<>())
                    .add(new Firma(m.nombre(), parametros(m.parametros()), m.tipoRetorno(), m.visibilidad(), m.esOverride(), c.nombre()));
        }
        return new DefinicionClaseExterna(c.nombre(), c.superClase(), c.visibilidad(), paquete,
                atributos, constructores, metodos);
    }

    private List<Parametro> parametros(List<NodoParametroZ> nodos) {
        List<Parametro> r = new ArrayList<>();
        for (NodoParametroZ p : nodos) r.add(new Parametro(p.nombre(), p.tipo(), 0));
        return r;
    }
}