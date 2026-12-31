package com.example.stack_over_pig2.comun.c3d.emisor.riscv.analisis;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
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
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

import java.util.ArrayList;
import java.util.List;

// Que operandos usa cada cuarteta. Crece en cada fase.
public class OperandosRiscV {

    public List<Operando> de(Cuarteta c) {
        if (c instanceof AsignacionVariable a) return List.of(a.destino(), a.valor());
        if (c instanceof Conversion v) return List.of(v.destino(), v.fuente());
        if (c instanceof OperacionBinaria b) return List.of(b.destino(), b.izquierda(), b.derecha());
        if (c instanceof OperacionUnaria u) return List.of(u.destino(), u.operando());
        if (c instanceof SaltoCondicional s) return List.of(s.izquierda(), s.derecha());
        if (c instanceof ImprimirConsola i) return List.of(i.valor());
        if (c instanceof RetornoFuncion r && r.valor() != null) return List.of(r.valor());
        if (c instanceof NuevoObjeto x) return List.of(x.destino());
        Invocacion inv = Invocacion.de(c);
        if (inv != null) {
            List<Operando> res = new ArrayList<>(inv.argumentos());
            if (inv.destino() != null) res.add(inv.destino());
            return res;
        }
        if (c instanceof Concatenar x) return List.of(x.destino(), x.izquierda(), x.derecha());
        if (c instanceof CompararTexto x) return List.of(x.destino(), x.izquierda(), x.derecha());
        if (c instanceof LeerConsola x) return List.of(x.destino());
        if (c instanceof NuevoArreglo x) return List.of(x.destino(), x.tamano());
        if (c instanceof CargaElemento x) return List.of(x.destino(), x.arreglo(), x.indice());
        if (c instanceof GuardaElemento x) return List.of(x.arreglo(), x.indice(), x.valor());
        if (c instanceof ReservaEstructura x) return List.of(x.destino());
        if (c instanceof CargaCampo x) return List.of(x.destino(), x.objeto());
        if (c instanceof GuardaCampo x) return List.of(x.objeto(), x.valor());
        return List.of();
    }
}