package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

/** Copia 'tamano' elementos de un arreglo a otro con un ciclo. */
public final class CopiadorArreglos {

    private CopiadorArreglos() { }

    public static void copiar(CuerpoFuncion cuerpo, Operando destino, Operando fuente, int tamano, String tipoElemento) {
        Temporal k = cuerpo.nuevoTemporal(TiposCanonicos.ENTERO);
        int inicio = cuerpo.nuevaEtiqueta();
        int fin = cuerpo.nuevaEtiqueta();
        cuerpo.emitir(new AsignacionVariable(k, new Literal(0, TiposCanonicos.ENTERO)));
        cuerpo.emitir(new Etiqueta(inicio));
        cuerpo.emitir(new SaltoCondicional(k, ">=", new Literal(tamano, TiposCanonicos.ENTERO), fin));
        Temporal valor = cuerpo.nuevoTemporal(tipoElemento);
        cuerpo.emitir(new CargaElemento(valor, fuente, k));
        cuerpo.emitir(new GuardaElemento(destino, k, valor));
        cuerpo.emitir(new OperacionBinaria(k, k, "+", new Literal(1, TiposCanonicos.ENTERO)));
        cuerpo.emitir(new Salto(inicio));
        cuerpo.emitir(new Etiqueta(fin));
    }
}