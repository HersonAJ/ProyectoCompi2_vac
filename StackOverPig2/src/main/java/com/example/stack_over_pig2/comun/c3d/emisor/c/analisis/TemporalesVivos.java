package com.example.stack_over_pig2.comun.c3d.emisor.c.analisis;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaConReceptor;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaMetodo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoArreglo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoObjeto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.ReservaEstructura;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.CompararTexto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.Concatenar;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionUnaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.Conversion;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Que temporales se siguen usando despues de una cuarteta (los que hay que guardar).
public class TemporalesVivos {

    private final AnalizadorOperandos analizador = new AnalizadorOperandos();

    public Set<String> despuesDe(FuncionC3D f, Cuarteta llamada) {
        List<Cuarteta> codigo = new ArrayList<>();
        for (Cuarteta c : f.cuartetas()) codigo.add(c);

        Map<String, Integer> etiquetas = new HashMap<>();
        for (int i = 0; i < codigo.size(); i++) {
            if (codigo.get(i) instanceof Etiqueta et) etiquetas.put(String.valueOf(et.numero()), i);
        }

        // vivos.get(i) = temporales que se necesitan al entrar a la cuarteta i.
        List<Set<String>> vivos = new ArrayList<>();
        for (int i = 0; i < codigo.size(); i++) vivos.add(new LinkedHashSet<>());

        // Se recorre de abajo hacia arriba hasta que nada cambie (por los ciclos).
        boolean cambio = true;
        while (cambio) {
            cambio = false;
            for (int i = codigo.size() - 1; i >= 0; i--) {
                Cuarteta c = codigo.get(i);
                Set<String> entrada = salidaDe(i, codigo, vivos, etiquetas);
                String destino = destinoDe(c);
                if (destino != null) entrada.remove(destino);
                entrada.addAll(usadosPor(c));
                if (!entrada.equals(vivos.get(i))) {
                    vivos.set(i, entrada);
                    cambio = true;
                }
            }
        }

        for (int i = 0; i < codigo.size(); i++) {
            if (codigo.get(i) == llamada) {
                Set<String> res = salidaDe(i, codigo, vivos, etiquetas);
                String destino = destinoDe(llamada);
                if (destino != null) res.remove(destino); // lo escribe la llamada
                return res;
            }
        }
        return new LinkedHashSet<>();
    }

    // Union de lo que necesitan las cuartetas que pueden ejecutarse despues de la i.
    private Set<String> salidaDe(int i, List<Cuarteta> codigo, List<Set<String>> vivos,
                                 Map<String, Integer> etiquetas) {
        Set<String> res = new LinkedHashSet<>();
        Cuarteta c = codigo.get(i);
        Integer salto = null;
        if (c instanceof Salto s) salto = etiquetas.get(String.valueOf(s.etiqueta()));
        if (c instanceof SaltoCondicional sc) salto = etiquetas.get(String.valueOf(sc.etiqueta()));
        if (salto != null) res.addAll(vivos.get(salto));

        boolean sigue = !(c instanceof Salto) && !(c instanceof RetornoFuncion);
        if (sigue && i + 1 < codigo.size()) res.addAll(vivos.get(i + 1));
        return res;
    }

    private boolean tieneDestino(Cuarteta c) {
        return c instanceof AsignacionVariable || c instanceof OperacionBinaria || c instanceof OperacionUnaria
                || c instanceof Conversion || c instanceof Concatenar || c instanceof CompararTexto
                || c instanceof CargaElemento || c instanceof CargaCampo || c instanceof LeerConsola
                || c instanceof Llamada || c instanceof LlamadaMetodo || c instanceof LlamadaConReceptor
                || c instanceof NuevoArreglo || c instanceof ReservaEstructura || c instanceof NuevoObjeto;
    }

    // En operandosDe el destino siempre es el primero.
    private String destinoDe(Cuarteta c) {
        if (!tieneDestino(c)) return null;
        return analizador.operandosDe(c).get(0) instanceof Temporal t ? t.texto() : null;
    }

    private Set<String> usadosPor(Cuarteta c) {
        List<Operando> ops = analizador.operandosDe(c);
        Set<String> res = new LinkedHashSet<>();
        for (int i = tieneDestino(c) ? 1 : 0; i < ops.size(); i++) {
            if (ops.get(i) instanceof Temporal t) res.add(t.texto());
        }
        return res;
    }
}