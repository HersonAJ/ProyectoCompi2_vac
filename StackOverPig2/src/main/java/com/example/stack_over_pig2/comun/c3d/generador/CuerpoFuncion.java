package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.fabricas.FabricaEtiquetas;
import com.example.stack_over_pig2.comun.c3d.fabricas.FabricaTemporales;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Estado de la función que se está generando: sus cuartetas, temporales, nombres locales y ciclos abiertos. */
public class CuerpoFuncion {

    private final List<Cuarteta> cuartetas = new ArrayList<>();
    private final FabricaTemporales temporales = new FabricaTemporales();
    private final FabricaEtiquetas etiquetas;
    private final TablaNombresLocales nombres = new TablaNombresLocales();
    private final Deque<ContextoCiclo> ciclos = new ArrayDeque<>();

    public CuerpoFuncion(FabricaEtiquetas etiquetas) { this.etiquetas = etiquetas; }

    public void emitir(Cuarteta c) { cuartetas.add(c); }
    public Temporal nuevoTemporal(String tipo) { return temporales.nuevo(tipo); }
    public int nuevaEtiqueta() { return etiquetas.nueva(); }
    public TablaNombresLocales nombres() { return nombres; }
    public List<Cuarteta> cuartetas() { return cuartetas; }

    public void entrarCiclo(int continuar, int romper) { ciclos.push(new ContextoCiclo(continuar, romper)); }
    public void salirCiclo() { ciclos.pop(); }
    public ContextoCiclo cicloActual() { return ciclos.peek(); }
}