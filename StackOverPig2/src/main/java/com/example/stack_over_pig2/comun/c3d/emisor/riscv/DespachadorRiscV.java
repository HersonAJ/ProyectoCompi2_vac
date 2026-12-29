package com.example.stack_over_pig2.comun.c3d.emisor.riscv;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionUnaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.Conversion;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores.*;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.MarcoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

import java.util.Map;

// Decide que emisor atiende cada cuarteta. Se crea uno por funcion.
public class DespachadorRiscV {

    private final EmisorAsignacion asignacion;
    private final EmisorAritmetica aritmetica;
    private final EmisorControlFlujo control;
    private final EmisorEntradaSalida entradaSalida;
    private final EmisorLlamadas llamadas;

    public DespachadorRiscV(ContextoRiscV ctx, FuncionC3D f, MarcoRiscV marco,
                            Map<String, FuncionC3D> funciones) {
        AccesoOperandos acceso = new AccesoOperandos(ctx, marco);
        this.asignacion = new EmisorAsignacion(acceso);
        this.aritmetica = new EmisorAritmetica(ctx, acceso);
        this.control = new EmisorControlFlujo(ctx, acceso, f);
        this.entradaSalida = new EmisorEntradaSalida(ctx, acceso);
        this.llamadas = new EmisorLlamadas(ctx, acceso, f, funciones);
    }

    public void emitir(Cuarteta c) {
        if (c instanceof AsignacionVariable a) asignacion.emitir(a);
        else if (c instanceof Conversion v) asignacion.emitirConversion(v);
        else if (c instanceof OperacionBinaria b) aritmetica.emitirBinaria(b);
        else if (c instanceof OperacionUnaria u) aritmetica.emitirUnaria(u);
        else if (c instanceof Etiqueta e) control.emitirEtiqueta(e);
        else if (c instanceof Salto s) control.emitirSalto(s);
        else if (c instanceof SaltoCondicional s) control.emitirSaltoCondicional(s);
        else if (c instanceof Llamada l) llamadas.emitirLlamada(l);
        else if (c instanceof RetornoFuncion r) llamadas.emitirRetorno(r);
        else if (c instanceof ImprimirConsola i) entradaSalida.emitirImprimir(i);
        else throw new UnsupportedOperationException("RISC-V: cuarteta aun no soportada: " + c.texto());
    }
}