package com.example.stack_over_pig2.piglatin.c3d.lugares;

import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;

public record LugarVariable(Variable variable) implements Lugar {
    @Override public String tipo() { return variable.tipo(); }
    @Override public Operando cargar(CuerpoFuncion cuerpo) { return variable; }
    @Override public void guardar(CuerpoFuncion cuerpo, Operando valor) {
        cuerpo.emitir(new AsignacionVariable(variable, valor));
    }
}