package com.example.stack_over_pig2.comun.c3d.emisor.c.analisis;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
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
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;

import java.util.ArrayList;
import java.util.List;

// Responde que operandos y que variables usa cada cuarteta.
public class AnalizadorOperandos {

    // Devuelve todos los operandos de una cuarteta en orden: destino primero, luego fuentes t1 = x + 2 → [t1, x, 2]
    public List<Operando> operandosDe(Cuarteta c) {
        List<Operando> res = new ArrayList<>();
        if (c instanceof AsignacionVariable a) { res.add(a.destino()); res.add(a.valor()); }
        else if (c instanceof OperacionBinaria b) { res.add(b.destino()); res.add(b.izquierda()); res.add(b.derecha()); }
        else if (c instanceof OperacionUnaria u) { res.add(u.destino()); res.add(u.operando()); }
        else if (c instanceof Conversion conv) { res.add(conv.destino()); res.add(conv.fuente()); }
        else if (c instanceof Concatenar conc) { res.add(conc.destino()); res.add(conc.izquierda()); res.add(conc.derecha()); }
        else if (c instanceof CompararTexto cmp) { res.add(cmp.destino()); res.add(cmp.izquierda()); res.add(cmp.derecha()); }
        else if (c instanceof SaltoCondicional sc) { res.add(sc.izquierda()); res.add(sc.derecha()); }
        else if (c instanceof CargaElemento ce) { res.add(ce.destino()); res.add(ce.arreglo()); res.add(ce.indice()); }
        else if (c instanceof GuardaElemento ge) { res.add(ge.arreglo()); res.add(ge.indice()); res.add(ge.valor()); }
        else if (c instanceof CargaCampo cc) { res.add(cc.destino()); res.add(cc.objeto()); }
        else if (c instanceof GuardaCampo gc) { res.add(gc.objeto()); res.add(gc.valor()); }
        else if (c instanceof ImprimirConsola imp) { res.add(imp.valor()); }
        else if (c instanceof LeerConsola leer) { res.add(leer.destino()); }
        else if (c instanceof RetornoFuncion ret) { res.add(ret.valor()); }
        else if (c instanceof Llamada ll) { res.add(ll.destino()); res.addAll(ll.argumentos()); }
        else if (c instanceof LlamadaMetodo lm) { res.add(lm.destino()); res.add(lm.receptor()); res.addAll(lm.argumentos()); }
        else if (c instanceof LlamadaConReceptor lcr) {
            res.add(lcr.destino());
            res.add(lcr.receptor());
            res.addAll(lcr.argumentos());
        }
        else if (c instanceof NuevoArreglo na) { res.add(na.destino()); res.add(na.tamano()); }
        else if (c instanceof ReservaEstructura re) { res.add(re.destino()); }
        else if (c instanceof NuevoObjeto no) { res.add(no.destino()); }
        return res;
    }

    // Las variables son los operandos de tipo Variable, en el mismo orden.
    // Solo las variables de la cuarteta.  t1 = x + 2 → [x]
    public List<Variable> variablesDe(Cuarteta c) {
        List<Variable> res = new ArrayList<>();
        for (Operando op : operandosDe(c)) {
            if (op instanceof Variable v) res.add(v);
        }
        return res;
    }
}