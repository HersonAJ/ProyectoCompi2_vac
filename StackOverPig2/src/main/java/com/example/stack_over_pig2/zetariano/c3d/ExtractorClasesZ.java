package com.example.stack_over_pig2.zetariano.c3d;

import com.example.stack_over_pig2.comun.c3d.programa.CampoC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.MetodoC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoClaseZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoMetodo;
import com.example.stack_over_pig2.zetariano.ast.nodos.Visibilidad;

import java.util.ArrayList;
import java.util.List;

/** La descripción de la clase para los emisores: padre, atributos propios y métodos, sin offsets ni tamaños. */
public final class ExtractorClasesZ {

    private ExtractorClasesZ() { }

    public static ClaseC3D convertir(NodoClaseZ clase) {
        List<CampoC3D> atributos = clase.atributos().stream()
                .map(a -> new CampoC3D(a.nombre(), TiposCanonicos.canonico(a.tipo()) + "[]".repeat(a.dimensiones()), 0))
                .toList();
        List<MetodoC3D> metodos = new ArrayList<>();
        for (NodoMetodo m : clase.metodos()) {
            List<String> tipos = CatalogoClasesZ.tiposDe(m.parametros());
            metodos.add(new MetodoC3D(m.nombre(), CatalogoClasesZ.nombreMetodo(clase.nombre(), m.nombre(), tipos),
                    tipos, m.visibilidad() == Visibilidad.PRIVADO));
        }
        return new ClaseC3D(clase.nombre(), clase.superClase(), atributos, metodos);
    }
}