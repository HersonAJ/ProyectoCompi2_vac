package com.example.stack_over_pig2.comun.c3d.emisor.c.analisis;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaConReceptor;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaMetodo;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Asigna un id de retorno a cada llamada para saber a donde volver.
public class RegistroRetornos {

    private final Map<Object, Integer> idDeLlamada = new IdentityHashMap<>();
    private final Map<String, List<Integer>> idsDeFuncion = new LinkedHashMap<>();
    private int siguienteIdRetorno = 1;

    // Asigna id único a cada llamada.  Llamada(foo) → id=1; Llamada(bar) → id=2.
    public void registrar(ProgramaC3D programa) {
        for (FuncionC3D f : programa.funciones()) {
            for (Cuarteta c : f.cuartetas()) {
                if (c instanceof Llamada ll) agregar(ll, ll.funcion());
                else if (c instanceof LlamadaMetodo lm) agregar(lm, lm.funcion());
                else if (c instanceof LlamadaConReceptor lcr) agregar(lcr, lcr.metodo());
            }
        }
    }

    private void agregar(Cuarteta llamada, String funcion) {
        int id = siguienteIdRetorno++;
        idDeLlamada.put(llamada, id);
        idsDeFuncion.computeIfAbsent(funcion, k -> new ArrayList<>()).add(id);
    }

    // Id de una llamada concreta  idDe(llamadaFoo) → 1; idDe(noLlamada) → 0.
    public int idDe(Cuarteta llamada) { return idDeLlamada.getOrDefault(llamada, 0); }

    public List<Integer> idsDe(String funcion) { return idsDeFuncion.getOrDefault(funcion, List.of()); }
}