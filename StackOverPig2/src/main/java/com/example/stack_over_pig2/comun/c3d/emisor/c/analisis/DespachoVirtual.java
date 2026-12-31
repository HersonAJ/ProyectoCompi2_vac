package com.example.stack_over_pig2.comun.c3d.emisor.c.analisis;

import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.MetodoC3D;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

// Que funcion ejecuta cada clase cuando se llama a un metodo virtual.
public final class DespachoVirtual {

    private DespachoVirtual() { }

    // Numero que se guarda en el objeto: 1, 2, 3...
    public static int idDe(Map<String, ClaseC3D> clases, String clase) {
        return new ArrayList<>(clases.keySet()).indexOf(clase) + 1;
    }

    // clase -> funcion que le toca. Vacio si no es un metodo sobrescribible.
    public static Map<String, String> destinos(Map<String, ClaseC3D> clases, String funcion) {
        Map<String, String> res = new LinkedHashMap<>();
        for (ClaseC3D declara : clases.values()) {
            for (MetodoC3D m : declara.metodos()) {
                if (m.privado() || !m.funcion().equals(funcion)) continue;
                String firma = funcion.substring(declara.nombre().length() + 1);
                for (ClaseC3D c : clases.values()) {
                    if (desciende(clases, c, declara)) res.put(c.nombre(), implementacion(clases, c, firma));
                }
                return res;
            }
        }
        return res;
    }

    private static boolean desciende(Map<String, ClaseC3D> clases, ClaseC3D clase, ClaseC3D base) {
        for (ClaseC3D c = clase; c != null; c = clases.get(c.padre())) {
            if (c.nombre().equals(base.nombre())) return true;
        }
        return false;
    }

    // Se sube por los padres hasta la primera clase que tenga el metodo.
    private static String implementacion(Map<String, ClaseC3D> clases, ClaseC3D clase, String firma) {
        for (ClaseC3D c = clase; c != null; c = clases.get(c.padre())) {
            String buscada = c.nombre() + "_" + firma;
            for (MetodoC3D m : c.metodos()) {
                if (!m.privado() && m.funcion().equals(buscada)) return buscada;
            }
        }
        return null;
    }
}