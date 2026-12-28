package com.example.stack_over_pig2.comun.c3d.emisor.c.analisis;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static com.example.stack_over_pig2.comun.c3d.emisor.c.Nombres.*;

// Junta los nombres que hay que declarar al inicio del archivo C.
public class RecolectorDeclaraciones {

    private final AnalizadorOperandos analizador;
    private final Set<String> temporales = new LinkedHashSet<>();
    private final Set<String> dVariables = new LinkedHashSet<>();
    private final Set<String> extras = new LinkedHashSet<>();

    public RecolectorDeclaraciones(AnalizadorOperandos analizador) {
        this.analizador = analizador;
    }

    // Junta nombres a declarar al inicio del C.  temporales [t0,t1], dVariables [d_x,d_y], extras fijos.
    public void recolectar(ProgramaC3D programa) {
        for (FuncionC3D f : programa.funciones()) {
            for (Cuarteta c : f.cuartetas()) {
                for (Operando op : analizador.operandosDe(c)) {
                    if (op instanceof Temporal t) temporales.add(t.texto());
                }
                for (Variable v : analizador.variablesDe(c)) dVariables.add("d_" + v.nombre());
            }
        }
        // Auxiliares fijos que usan los bucles generados.
        extras.addAll(List.of(T_DIR, T_IDX, T_BASE, T_P, T_ID, T_CAD, T_CAR,
                T_IZQ, T_DER, T_C1, T_C2, "t_concat", "t_cmp",
                "t_num", "t_div", "t_dig", "t_frac"));
    }

    public Set<String> temporales() { return temporales; }

    public Set<String> dVariables() { return dVariables; }

    public Set<String> extras() { return extras; }
}