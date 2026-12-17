package com.example.stack_over_pig2.zetariano.semantica.validadores.acceso;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.zetariano.ast.nodos.Visibilidad;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.TablaSimbolosZ;

import java.util.List;

/**
 * Categoria: ACCESO.
 *   public     -> cualquiera.
 *   private    -> solo la clase que lo declara.
 *   protected  -> mismo paquete o subclase.
 *   (ninguno)  -> solo el mismo paquete.
 */
public class ControlAccesoZ {

    private final TablaSimbolosZ tabla;
    private final List<ErrorSemantico> errores;

    public ControlAccesoZ(TablaSimbolosZ tabla, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.errores = errores;
    }

    public boolean esAccesible(Visibilidad visibilidad, String claseDeclarante) {
        if (visibilidad == null || claseDeclarante == null) return true;
        String actual = tabla.getNombreClase();
        if (claseDeclarante.equals(actual)) return true;

        boolean mismoPaquete = tabla.paqueteDe(claseDeclarante).equals(tabla.getPaquete());
        return switch (visibilidad) {
            case PUBLICO -> true;
            case PRIVADO -> false;
            case PAQUETE -> mismoPaquete;
            case PROTEGIDO -> mismoPaquete || tabla.esSubtipo(actual, claseDeclarante);
        };
    }

    public boolean verificar(Visibilidad visibilidad, String claseDeclarante, String miembro,
                             String tipoMiembro, int linea, int columna) {
        if (esAccesible(visibilidad, claseDeclarante)) return true;
        errores.add(new ErrorSemantico(linea, columna, "Acceso no permitido",
                tipoMiembro + " '" + miembro + "' es " + descripcion(visibilidad)
                        + " en la clase '" + claseDeclarante
                        + "' y no se puede usar desde '" + tabla.getNombreClase() + "'"));
        return false;
    }

    private String descripcion(Visibilidad v) {
        return switch (v) {
            case PUBLICO -> "public";
            case PRIVADO -> "private";
            case PROTEGIDO -> "protected";
            case PAQUETE -> "visible solo dentro de su paquete";
        };
    }
}