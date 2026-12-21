package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CopiaEstructura;
import com.example.stack_over_pig2.comun.c3d.generador.ConversorTipos;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.AsignacionP;
import com.example.stack_over_pig2.piglatin.c3d.lugares.Lugar;
import com.example.stack_over_pig2.piglatin.c3d.lugares.LugarVariable;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

/** 'destino = valor': variable, elemento de arreglo, campo, o copia completa de una estructura. */
public class GeneradorAsignacionesPig {

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresionesPig expresiones;
    private final ResolvedorLugares lugares;
    private final TablaSimbolosPig tabla;

    public GeneradorAsignacionesPig(CuerpoFuncion cuerpo, GeneradorExpresionesPig expresiones,
                                    ResolvedorLugares lugares, TablaSimbolosPig tabla) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
        this.lugares = lugares;
        this.tabla = tabla;
    }

    public void asignar(AsignacionP a) {
        Operando valor = expresiones.generar(a.valor());     // primero el valor, como en el generador anterior
        Lugar destino = lugares.resolver(a.destino());

        if (tabla.buscarEstructura(destino.tipo()).isPresent()) {
            if (!(destino instanceof LugarVariable)) {
                throw new UnsupportedOperationException("Pig C3D: copiar una estructura a un campo no está soportado");
            }
            cuerpo.emitir(new CopiaEstructura(destino.cargar(cuerpo), valor));
            return;
        }
        destino.guardar(cuerpo, ConversorTipos.a(cuerpo, valor, destino.tipo()));
    }
}