package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.fabricas.FabricaEtiquetas;
import com.example.stack_over_pig2.comun.c3d.fabricas.FabricaTemporales;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Estado de la función que se está generando: cuartetas, temporales, nombres locales, ciclos abiertos y tipo de retorno. */
public class CuerpoFuncion {

    private final List<Cuarteta> cuartetas = new ArrayList<>();
    private final FabricaTemporales temporales = new FabricaTemporales();
    private final FabricaEtiquetas etiquetas;
    private final TablaNombresLocales nombres = new TablaNombresLocales();
    private final Deque<ContextoCiclo> ciclos = new ArrayDeque<>();
    private String tipoRetorno = TiposCanonicos.VACIO;
    private String claseActual;

    public CuerpoFuncion(FabricaEtiquetas etiquetas) { this.etiquetas = etiquetas; }

    public void emitir(Cuarteta c) { cuartetas.add(c); }
    public Temporal nuevoTemporal(String tipo) { return temporales.nuevo(tipo); }
    public int nuevaEtiqueta() { return etiquetas.nueva(); }
    public TablaNombresLocales nombres() { return nombres; }
    public List<Cuarteta> cuartetas() { return cuartetas; }

    public String tipoRetorno() { return tipoRetorno; }
    public void tipoRetorno(String tipo) { this.tipoRetorno = tipo; }

    public void entrarCiclo(int continuar, int romper) { ciclos.push(new ContextoCiclo(continuar, romper)); }
    public void salirCiclo() { ciclos.pop(); }

    /** 'romper' sale del switch; 'continuar' sigue siendo el del ciclo exterior (-1 si no hay). */
    public void entrarSwitch(int fin) {
        ContextoCiclo exterior = ciclos.peek();
        ciclos.push(new ContextoCiclo(exterior == null ? -1 : exterior.etiquetaContinuar(), fin));
    }
    public void salirSwitch() { ciclos.pop(); }

    public ContextoCiclo cicloActual() { return ciclos.peek(); }

    public String claseActual() { return claseActual; }
    public void claseActual(String clase) { this.claseActual = clase; }
}