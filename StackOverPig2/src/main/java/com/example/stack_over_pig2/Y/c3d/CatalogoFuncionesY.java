package com.example.stack_over_pig2.Y.c3d;

import com.example.stack_over_pig2.Y.ast.nodos.NodoFuncion;
import com.example.stack_over_pig2.Y.ast.nodos.NodoParametro;
import com.example.stack_over_pig2.Y.ast.nodos.NodoProgramaY;
import com.example.stack_over_pig2.comun.c3d.generador.CatalogoFunciones;
import com.example.stack_over_pig2.comun.c3d.generador.FirmaFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.NombresFunciones;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Las funciones de un archivo .y con su nombre en el C3D (nombre_tipo1_tipo2). */
public class CatalogoFuncionesY implements CatalogoFunciones {

    private final Map<String, FirmaFuncion> firmas = new LinkedHashMap<>();

    public CatalogoFuncionesY(NodoProgramaY.Programa programa) {
        for (NodoFuncion f : programa.funciones()) {
            NodoFuncion.Funcion fn = (NodoFuncion.Funcion) f;
            firmas.put(fn.nombre(), firma(fn));
        }
    }

    @Override
    public Optional<FirmaFuncion> buscar(String nombreFuente) { return Optional.ofNullable(firmas.get(nombreFuente)); }

    private static FirmaFuncion firma(NodoFuncion.Funcion fn) {
        List<String> tipos = fn.parametros().stream().map(p -> tipoParametro((NodoParametro.Parametro) p)).toList();
        return new FirmaFuncion(NombresFunciones.de(fn.nombre(), tipos), tipos,
                TiposCanonicos.canonico(fn.tipoRetorno()));
    }

    /** Un arreglo termina en "[]"; una estructura conserva su nombre (se pasa por referencia). */
    static String tipoParametro(NodoParametro.Parametro p) {
        String base = TiposCanonicos.canonico(p.tipoPrimitivo() != null ? p.tipoPrimitivo() : p.tipoEstructura());
        return p.esArreglo() ? base + "[]" : base;
    }
}