package com.example.stack_over_pig2.Y.c3d;

import com.example.stack_over_pig2.Y.ast.nodos.NodoAtributo;
import com.example.stack_over_pig2.Y.ast.nodos.NodoEstructura;
import com.example.stack_over_pig2.Y.ast.nodos.NodoProgramaY;
import com.example.stack_over_pig2.comun.c3d.generador.ResolvedorCampos;
import com.example.stack_over_pig2.comun.c3d.programa.CampoC3D;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Estructuras globales del archivo, más las locales a medida que se declaran dentro de una función. */
public class ResolvedorCamposY implements ResolvedorCampos {

    private final Map<String, EstructuraC3D> estructuras = new LinkedHashMap<>();

    public ResolvedorCamposY(NodoProgramaY.Programa programa) {
        for (NodoEstructura e : programa.estructuras()) registrar((NodoEstructura.Estructura) e);
    }

    public EstructuraC3D registrar(NodoEstructura.Estructura e) {
        List<CampoC3D> campos = new ArrayList<>();
        for (NodoAtributo a : e.atributos()) {
            NodoAtributo.Atributo at = (NodoAtributo.Atributo) a;
            String tipo = TiposCanonicos.canonico(at.tipoPrimitivo() != null ? at.tipoPrimitivo() : at.tipoEstructura());
            boolean arreglo = at.tamanoArreglo() > 0;
            campos.add(new CampoC3D(at.nombre(), tipo + (arreglo ? "[]" : ""), arreglo ? at.tamanoArreglo() : 0));
        }
        EstructuraC3D resultado = new EstructuraC3D(e.nombre(), campos);
        estructuras.put(e.nombre(), resultado);
        return resultado;
    }

    @Override
    public Optional<Campo> buscar(String tipoObjeto, String campo) {
        EstructuraC3D e = estructuras.get(tipoObjeto);
        if (e == null) return Optional.empty();
        return e.campos().stream().filter(c -> c.nombre().equals(campo))
                .map(c -> new Campo(c.tipo(), c.tamano())).findFirst();
    }

    @Override
    public Optional<EstructuraC3D> estructura(String nombre) { return Optional.ofNullable(estructuras.get(nombre)); }
}