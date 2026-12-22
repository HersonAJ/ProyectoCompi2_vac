package com.example.stack_over_pig2.zetariano.c3d;

import com.example.stack_over_pig2.comun.c3d.generador.CatalogoClases;
import com.example.stack_over_pig2.comun.c3d.generador.MetodoResuelto;
import com.example.stack_over_pig2.comun.c3d.generador.NombresFunciones;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.zetariano.ast.nodos.*;

import java.util.*;

/** Las clases .z conocidas, tomadas de sus AST. Resuelve métodos y constructores (con sobrecarga y herencia) para Pig y para Z. */
public class CatalogoClasesZ implements CatalogoClases {

    private final Map<String, NodoClaseZ> clases = new LinkedHashMap<>();

    public CatalogoClasesZ(List<NodoClaseZ> lista) {
        for (NodoClaseZ c : lista) clases.putIfAbsent(c.nombre(), c);
    }

    /** La clase y sus ancestros, de la más derivada a la raíz. */
    public List<NodoClaseZ> cadena(String clase) {
        List<NodoClaseZ> resultado = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        String actual = clase;
        while (actual != null && vistos.add(actual)) {
            NodoClaseZ c = clases.get(actual);
            if (c == null) break;
            resultado.add(c);
            actual = c.superClase();
        }
        return resultado;
    }

    public Optional<NodoAtributoZ> atributo(String clase, String nombre) {
        for (NodoClaseZ c : cadena(clase)) {
            for (NodoAtributoZ a : c.atributos()) if (a.nombre().equals(nombre)) return Optional.of(a);
        }
        return Optional.empty();
    }

    @Override
    public Optional<String> padre(String clase) {
        NodoClaseZ c = clases.get(clase);
        return c == null ? Optional.empty() : Optional.ofNullable(c.superClase());
    }

    @Override
    public Optional<MetodoResuelto> metodo(String clase, String nombre, List<String> tiposArgs) {
        return buscar(cadena(clase), nombre, tiposArgs);
    }

    @Override
    public Optional<MetodoResuelto> metodoDelPadre(String clase, String nombre, List<String> tiposArgs) {
        List<NodoClaseZ> cadena = cadena(clase);
        return buscar(cadena.subList(Math.min(1, cadena.size()), cadena.size()), nombre, tiposArgs);
    }

    @Override
    public Optional<MetodoResuelto> constructor(String clase, List<String> tiposArgs) {
        NodoClaseZ c = clases.get(clase);
        if (c == null) return Optional.empty();
        if (c.constructores().isEmpty()) {   // constructor predeterminado implícito
            return tiposArgs.isEmpty()
                    ? Optional.of(new MetodoResuelto(nombreConstructor(clase, List.of()), List.of(), TiposCanonicos.VACIO, false))
                    : Optional.empty();
        }
        for (boolean exacto : new boolean[]{true, false}) {
            for (NodoConstructor k : c.constructores()) {
                List<String> tipos = tiposDe(k.parametros());
                if (exacto ? tipos.equals(tiposArgs) : compatibles(tipos, tiposArgs)) {
                    return Optional.of(new MetodoResuelto(nombreConstructor(clase, tipos), tipos, TiposCanonicos.VACIO, false));
                }
            }
        }
        return Optional.empty();
    }

    /** Primero coincidencia exacta de tipos, de la clase más cercana a la raíz; después, con promoción y subtipos. */
    private Optional<MetodoResuelto> buscar(List<NodoClaseZ> cadena, String nombre, List<String> tiposArgs) {
        for (boolean exacto : new boolean[]{true, false}) {
            for (NodoClaseZ c : cadena) {
                for (NodoMetodo m : c.metodos()) {
                    if (!m.nombre().equals(nombre)) continue;
                    List<String> tipos = tiposDe(m.parametros());
                    if (exacto ? tipos.equals(tiposArgs) : compatibles(tipos, tiposArgs)) {
                        return Optional.of(new MetodoResuelto(nombreMetodo(c.nombre(), m.nombre(), tipos), tipos,
                                TiposCanonicos.canonico(m.tipoRetorno()), m.visibilidad() != Visibilidad.PRIVADO));
                    }
                }
            }
        }
        return Optional.empty();
    }

    private boolean compatibles(List<String> parametros, List<String> argumentos) {
        if (parametros.size() != argumentos.size()) return false;
        for (int i = 0; i < parametros.size(); i++) if (!asignable(parametros.get(i), argumentos.get(i))) return false;
        return true;
    }

    private boolean asignable(String destino, String origen) {
        if (destino.equals(origen)) return true;
        if (TiposCanonicos.NULO.equals(origen)) return !esPrimitivo(destino);
        if (TiposCanonicos.DECIMAL.equals(destino)) return TiposCanonicos.ENTERO.equals(origen) || TiposCanonicos.CARACTER.equals(origen);
        if (TiposCanonicos.ENTERO.equals(destino)) return TiposCanonicos.CARACTER.equals(origen);
        return cadena(origen).stream().anyMatch(c -> c.nombre().equals(destino));   // un hijo donde se espera el padre
    }

    private boolean esPrimitivo(String t) {
        return TiposCanonicos.ENTERO.equals(t) || TiposCanonicos.DECIMAL.equals(t)
                || TiposCanonicos.CARACTER.equals(t) || TiposCanonicos.BOOLEANO.equals(t);
    }

    public static List<String> tiposDe(List<NodoParametroZ> parametros) {
        return parametros.stream().map(p -> TiposCanonicos.canonico(p.tipo())).toList();
    }

    public static String nombreMetodo(String clase, String metodo, List<String> tipos) {
        return NombresFunciones.de(clase + "_" + metodo, tipos);
    }

    public static String nombreConstructor(String clase, List<String> tipos) {
        return NombresFunciones.de(clase + "_constructor", tipos);
    }
}