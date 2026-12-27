package com.example.stack_over_pig2.comun.c3d.emisor.c.memoria;

import com.example.stack_over_pig2.comun.c3d.programa.CampoC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;

import java.util.LinkedHashMap;
import java.util.Map;

// Como se acomodan estructuras y objetos en el heap: offsets de campos y tamanos.
public class DisposicionObjetos {

    private final Map<String, EstructuraC3D> estructuras;
    private final Map<String, ClaseC3D> clases;

    public DisposicionObjetos(Map<String, EstructuraC3D> estructuras, Map<String, ClaseC3D> clases) {
        this.estructuras = estructuras;
        this.clases = clases;
    }

    // Posiciones que ocupa un campo (un arreglo con tamano guarda ademas su largo).
    private int tamanoCampo(CampoC3D c) {
        return c.tipo().endsWith("[]") ? (c.tamano() > 0 ? c.tamano() + 1 : 1) : 1;
    }

    // Offset de un campo dentro de una estructura o clase (con herencia).
    public int offsetCampo(String tipo, String campo) {
        EstructuraC3D e = estructuras.get(tipo);
        if (e != null) {
            int off = 0;
            for (CampoC3D c : e.campos()) {
                if (c.nombre().equals(campo)) return off;
                off += tamanoCampo(c);
            }
        }
        ClaseC3D cl = clases.get(tipo);
        if (cl != null) return offsetCampoEnClase(cl, campo);
        return 0;
    }

    private int offsetCampoEnClase(ClaseC3D clase, String campo) {
        if (clase.padre() != null) {
            ClaseC3D padre = clases.get(clase.padre());
            if (padre != null) {
                int enPadre = offsetCampoEnClase(padre, campo);
                if (enPadre >= 0) return enPadre;
            }
        }
        int off = tamanoAtributos(clase.padre());
        for (CampoC3D c : clase.atributos()) {
            if (c.nombre().equals(campo)) return off;
            off += tamanoCampo(c);
        }
        return -1;
    }

    private int tamanoAtributos(String claseNombre) {
        if (claseNombre == null) return 0;
        ClaseC3D cl = clases.get(claseNombre);
        if (cl == null) return 0;
        int tam = 0;
        if (cl.padre() != null) tam += tamanoAtributos(cl.padre());
        for (CampoC3D c : cl.atributos()) {
            tam += tamanoCampo(c);
        }
        return tam;
    }

    // Tamano de una estructura (minimo 1).
    public int tamanoEstructura(String nombre) {
        EstructuraC3D e = estructuras.get(nombre);
        int tam = 0;
        if (e != null) {
            for (CampoC3D c : e.campos()) {
                tam += tamanoCampo(c);
            }
        }
        return tam == 0 ? 1 : tam;
    }

    // Campos arreglo con tamano de una estructura: offset del campo -> cantidad de elementos.
    public Map<Integer, Integer> arreglosDeEstructura(String nombre) {
        Map<Integer, Integer> res = new LinkedHashMap<>();
        EstructuraC3D e = estructuras.get(nombre);
        if (e == null) return res;
        int off = 0;
        for (CampoC3D c : e.campos()) {
            if (c.tipo().endsWith("[]") && c.tamano() > 0) res.put(off, c.tamano());
            off += tamanoCampo(c);
        }
        return res;
    }

    // Tamano de un objeto: atributos del padre mas los propios.
    public int tamanoObjeto(ClaseC3D clase) {
        int tam = 0;
        if (clase.padre() != null) {
            ClaseC3D padre = clases.get(clase.padre());
            if (padre != null) tam += tamanoObjeto(padre);
        }
        for (CampoC3D c : clase.atributos()) {
            tam += tamanoCampo(c);
        }
        return tam;
    }
}