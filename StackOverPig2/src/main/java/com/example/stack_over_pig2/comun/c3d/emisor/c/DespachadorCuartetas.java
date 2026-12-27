package com.example.stack_over_pig2.comun.c3d.emisor.c;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaConReceptor;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaMetodo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoArreglo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoObjeto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.ReservaEstructura;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.CompararTexto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.Concatenar;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionUnaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.Conversion;
import com.example.stack_over_pig2.comun.c3d.emisor.c.emisores.*;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

// Decide que emisor atiende cada cuarteta.
public class DespachadorCuartetas {

    private final EmisorOperaciones operaciones;
    private final EmisorTexto texto;
    private final EmisorControlFlujo control;
    private final EmisorArreglos arreglos;
    private final EmisorObjetos objetos;
    private final EmisorLlamadas llamadas;
    private final EmisorEntradaSalida entradaSalida;

    public DespachadorCuartetas(EmisorOperaciones operaciones, EmisorTexto texto, EmisorControlFlujo control,
                                EmisorArreglos arreglos, EmisorObjetos objetos, EmisorLlamadas llamadas,
                                EmisorEntradaSalida entradaSalida) {
        this.operaciones = operaciones;
        this.texto = texto;
        this.control = control;
        this.arreglos = arreglos;
        this.objetos = objetos;
        this.llamadas = llamadas;
        this.entradaSalida = entradaSalida;
    }

    public void emitir(Cuarteta c, FuncionC3D f) {
        if (c instanceof AsignacionVariable a) operaciones.emitirAsignacion(a, f);
        else if (c instanceof OperacionBinaria b) operaciones.emitirBinaria(b, f);
        else if (c instanceof OperacionUnaria u) operaciones.emitirUnaria(u, f);
        else if (c instanceof Conversion conv) operaciones.emitirConversion(conv, f);
        else if (c instanceof Concatenar conc) texto.emitirConcatenar(conc, f);
        else if (c instanceof CompararTexto cmp) texto.emitirCompararTexto(cmp, f);
        else if (c instanceof Etiqueta et) control.emitirEtiqueta(et);
        else if (c instanceof Salto s) control.emitirSalto(s);
        else if (c instanceof SaltoCondicional sc) control.emitirSaltoCondicional(sc, f);
        else if (c instanceof CargaElemento ce) arreglos.emitirCargaElemento(ce, f);
        else if (c instanceof GuardaElemento ge) arreglos.emitirGuardaElemento(ge, f);
        else if (c instanceof NuevoArreglo na) arreglos.emitirNuevoArreglo(na, f);
        else if (c instanceof CargaCampo cc) objetos.emitirCargaCampo(cc, f);
        else if (c instanceof GuardaCampo gc) objetos.emitirGuardaCampo(gc, f);
        else if (c instanceof ReservaEstructura re) objetos.emitirReservaEstructura(re, f);
        else if (c instanceof NuevoObjeto no) objetos.emitirNuevoObjeto(no, f);
        else if (c instanceof Llamada ll) llamadas.emitirLlamada(ll, f);
        else if (c instanceof LlamadaMetodo lm) llamadas.emitirLlamadaMetodo(lm, f);
        else if (c instanceof LlamadaConReceptor lcr) llamadas.emitirLlamadaConReceptor(lcr, f);
        else if (c instanceof RetornoFuncion ret) llamadas.emitirRetorno(ret, f);
        else if (c instanceof ImprimirConsola imp) entradaSalida.emitirImprimir(imp, f);
        else if (c instanceof LeerConsola leer) entradaSalida.emitirLeer(leer, f);
    }
}