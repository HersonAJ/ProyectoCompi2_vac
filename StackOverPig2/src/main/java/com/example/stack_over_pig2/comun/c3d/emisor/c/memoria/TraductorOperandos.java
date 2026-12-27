package com.example.stack_over_pig2.comun.c3d.emisor.c.memoria;

import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import static com.example.stack_over_pig2.comun.c3d.emisor.c.Nombres.*;

// Convierte operandos a texto en C y escribe asignaciones a un destino.
public class TraductorOperandos {

    private final ContextoEmision ctx;

    public TraductorOperandos(ContextoEmision ctx) {
        this.ctx = ctx;
    }

    // Convierte un operando a una expresion C (literal, temporal o acceso a stack).
    public String expr(Operando op, FuncionC3D f) {
        if (op instanceof Literal lit) {
            if (TiposCanonicos.TEXTO.equals(lit.tipo())) {
                String dir = ctx.literalesTexto().get(String.valueOf(lit.valor()));
                return dir != null ? dir : "0";
            }
            if (TiposCanonicos.CARACTER.equals(lit.tipo())) {
                return "(int)'" + lit.valor() + "'";
            }
            if (TiposCanonicos.BOOLEANO.equals(lit.tipo())) {
                return Boolean.TRUE.equals(lit.valor()) ? "1" : "0";
            }
            if (TiposCanonicos.NULO.equals(lit.tipo())) {
                return "0";
            }
            return String.valueOf(lit.valor());
        }
        if (op instanceof Temporal t) return t.texto();
        if (op instanceof Variable v) {
            int offset = ctx.marco().offsetDe(v, f);
            return STACK + "[(int)(" + P + " + " + offset + ")]";
        }
        return op.texto();
    }

    // Guarda una expresion en una variable (stack) o en un temporal.
    public void asignar(Operando destino, String exprValor, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        if (destino instanceof Variable v) {
            int offset = ctx.marco().offsetDe(v, f);
            String d = "d_" + v.nombre();
            out.append("    ").append(d).append(" = ").append(P).append(" + ").append(offset).append(";\n");
            out.append("    ").append(STACK).append("[(int)").append(d).append("] = ")
                    .append(exprValor).append(";\n");
        } else if (destino instanceof Temporal t) {
            out.append("    ").append(t.texto()).append(" = ").append(exprValor).append(";\n");
        }
    }
}