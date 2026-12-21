package com.example.stack_over_pig2.piglatin.c3d.lugares;

import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaCampo;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;

/** objeto.campo, con objeto o estructura como base. Si el campo es un arreglo, cargar devuelve su dirección. */
public record LugarCampo(Operando objeto, String campo, String tipoCampo) implements Lugar {
    @Override public String tipo() { return tipoCampo; }
    @Override public Operando cargar(CuerpoFuncion cuerpo) {
        var t = cuerpo.nuevoTemporal(tipoCampo);
        cuerpo.emitir(new CargaCampo(t, objeto, campo));
        return t;
    }
    @Override public void guardar(CuerpoFuncion cuerpo, Operando valor) {
        cuerpo.emitir(new GuardaCampo(objeto, campo, valor));
    }
}