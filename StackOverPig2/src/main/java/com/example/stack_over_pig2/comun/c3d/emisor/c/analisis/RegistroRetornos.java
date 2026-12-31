package com.example.stack_over_pig2.comun.c3d.emisor.c.analisis;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaConReceptor;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaMetodo;
import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Asigna un id de retorno a cada llamada para saber a donde volver.
public class RegistroRetornos {

    private final Map<String, ClaseC3D> clases;
    private final Map<Object, Integer> idDeLlamada = new IdentityHashMap<>();
    private final Map<String, List<Integer>> idsDeFuncion = new LinkedHashMap<>();
    private int siguienteIdRetorno = 1;

    public RegistroRetornos(Map<String, ClaseC3D> clases) {
        this.clases = clases;
    }

    public void registrar(ProgramaC3D programa) {
        for (FuncionC3D f : programa.funciones()) {
            for (Cuarteta c : f.cuartetas()) {
                if (c instanceof Llamada ll) agregar(ll, ll.funcion(), false);
                else if (c instanceof LlamadaMetodo lm) agregar(lm, lm.funcion(), lm.virtual());
                else if (c instanceof LlamadaConReceptor lcr) agregar(lcr, lcr.metodo(), lcr.virtual());
            }
        }
    }

    // Una llamada virtual puede terminar en varias funciones: todas deben conocer su id.
    private void agregar(Cuarteta llamada, String funcion, boolean virtual) {
        int id = siguienteIdRetorno++;
        idDeLlamada.put(llamada, id);

        Set<String> posibles = new LinkedHashSet<>();
        posibles.add(funcion);
        if (virtual) posibles.addAll(DespachoVirtual.destinos(clases, funcion).values());
        for (String f : posibles) idsDeFuncion.computeIfAbsent(f, k -> new ArrayList<>()).add(id);
    }

    public int idDe(Cuarteta llamada) { return idDeLlamada.getOrDefault(llamada, 0); }

    public List<Integer> idsDe(String funcion) { return idsDeFuncion.getOrDefault(funcion, List.of()); }
}