package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoArreglo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.List;

/** Arreglos de varias dimensiones: un ciclo reserva cada fila. Una dimensión sin tamaño (null) y las siguientes no se reservan. */
public final class ReservaArreglos {

    private ReservaArreglos() { }

    public static Operando reservar(CuerpoFuncion cuerpo, String tipoBase, List<Operando> tamanos) {
        return nivel(cuerpo, tipoBase, tamanos, 0);
    }

    private static Operando nivel(CuerpoFuncion cuerpo, String tipoBase, List<Operando> tamanos, int i) {
        int restantes = tamanos.size() - i - 1;
        String tipoElemento = tipoBase + "[]".repeat(restantes);
        Temporal arreglo = cuerpo.nuevoTemporal(tipoElemento + "[]");
        cuerpo.emitir(new NuevoArreglo(arreglo, tipoElemento, tamanos.get(i)));
        if (restantes == 0 || tamanos.get(i + 1) == null) return arreglo;

        Temporal k = cuerpo.nuevoTemporal(TiposCanonicos.ENTERO);
        int inicio = cuerpo.nuevaEtiqueta();
        int fin = cuerpo.nuevaEtiqueta();
        cuerpo.emitir(new AsignacionVariable(k, new Literal(0, TiposCanonicos.ENTERO)));
        cuerpo.emitir(new Etiqueta(inicio));
        cuerpo.emitir(new SaltoCondicional(k, ">=", tamanos.get(i), fin));
        Operando fila = nivel(cuerpo, tipoBase, tamanos, i + 1);
        cuerpo.emitir(new GuardaElemento(arreglo, k, fila));
        cuerpo.emitir(new OperacionBinaria(k, k, "+", new Literal(1, TiposCanonicos.ENTERO)));
        cuerpo.emitir(new Salto(inicio));
        cuerpo.emitir(new Etiqueta(fin));
        return arreglo;
    }
}