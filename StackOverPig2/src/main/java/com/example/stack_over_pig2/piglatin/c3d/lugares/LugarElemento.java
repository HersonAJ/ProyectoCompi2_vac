package com.example.stack_over_pig2.piglatin.c3d.lugares;

import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaElemento;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

/** arreglo[indice]. El arreglo y el índice ya se evaluaron al resolver el lugar. */
public record LugarElemento(Operando arreglo, Operando indice, String tipoElemento) implements Lugar {
    @Override public String tipo() { return tipoElemento; }
    @Override public Operando cargar(CuerpoFuncion cuerpo) {
        var t = cuerpo.nuevoTemporal(tipoElemento);
        cuerpo.emitir(new CargaElemento(t, arreglo, indice));
        return t;
    }
    @Override public void guardar(CuerpoFuncion cuerpo, Operando valor) {
        cuerpo.emitir(new GuardaElemento(arreglo, indice, valor));
    }
}