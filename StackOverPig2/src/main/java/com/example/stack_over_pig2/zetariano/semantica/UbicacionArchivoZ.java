package com.example.stack_over_pig2.zetariano.semantica;

import java.io.File;
import java.nio.file.Path;

// Donde esta el archivo .z y cual es la raíz del proyecto.
public record UbicacionArchivoZ(Path archivo, Path carpetaRaiz) {

    // Paquete que corresponde a la carpeta del archivo; "" si esta en la raíz, null si esta fuera de ella.
    public String paquetePorCarpeta() {
        return paqueteDeCarpeta(archivo.toAbsolutePath().normalize().getParent(), carpetaRaiz);
    }

    public static String paqueteDeCarpeta(Path carpeta, Path raiz) {
        Path r = raiz.toAbsolutePath().normalize();
        if (carpeta == null || !carpeta.startsWith(r)) return null;
        return r.relativize(carpeta).toString().replace(File.separatorChar, '.');
    }

    public String nombreArchivoSinExtension() {
        String n = archivo.getFileName().toString();
        int p = n.lastIndexOf('.');
        return p < 0 ? n : n.substring(0, p);
    }
}