package com.example.stack_over_pig2.comun.c3d.emisor.c.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.TraductorOperandos;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import static com.example.stack_over_pig2.comun.c3d.emisor.c.Nombres.*;

// Imprimir y leer de consola.
public class EmisorEntradaSalida {

    private final ContextoEmision ctx;
    private final TraductorOperandos traductor;

    public EmisorEntradaSalida(ContextoEmision ctx, TraductorOperandos traductor) {
        this.ctx = ctx;
        this.traductor = traductor;
    }

    // Imprime un valor (las cadenas caracter por caracter), con salto de linea opcional.
    public void emitirImprimir(ImprimirConsola imp, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        Operando valor = imp.valor();
        String tipo = valor.tipo();
        if (TiposCanonicos.TEXTO.equals(tipo)) {
            int n = ctx.nuevaEtiquetaAux();
            out.append("    ").append(T_CAD).append(" = ").append(traductor.expr(valor, f)).append(";\n");
            out.append("  L_imp_").append(n).append(":\n");
            out.append("    ").append(T_CAR).append(" = ").append(HEAP).append("[(int)").append(T_CAD).append("];\n");
            out.append("    if (").append(T_CAR).append(" == -1) goto L_imp_fin_").append(n).append(";\n");
            out.append("    printf(\"%c\", (char)").append(T_CAR).append(");\n");
            out.append("    ").append(T_CAD).append(" = ").append(T_CAD).append(" + 1;\n");
            out.append("    goto L_imp_").append(n).append(";\n");
            out.append("  L_imp_fin_").append(n).append(":\n");
        } else if (TiposCanonicos.DECIMAL.equals(tipo)) {
            out.append("    printf(\"%f\", ").append(traductor.expr(valor, f)).append(");\n");
        } else if (TiposCanonicos.CARACTER.equals(tipo)) {
            out.append("    printf(\"%c\", (char)").append(traductor.expr(valor, f)).append(");\n");
        } else {
            out.append("    printf(\"%d\", (int)").append(traductor.expr(valor, f)).append(");\n");
        }
        if (imp.saltoDeLinea()) out.append("    printf(\"%c\", 10);\n");
    }

    // Lee de consola y guarda en una variable local.
    public void emitirLeer(LeerConsola leer, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        if (leer.destino() instanceof Variable v) {
            int offset = ctx.marco().offsetDe(v, f);
            out.append("    ").append(T_DIR).append(" = ").append(P).append(" + ").append(offset).append(";\n");
            String formato = "%d";
            if (TiposCanonicos.DECIMAL.equals(v.tipo())) formato = "%f";
            else if (TiposCanonicos.CARACTER.equals(v.tipo())) formato = "%c";
            out.append("    scanf(\"").append(formato).append("\", &").append(STACK).append("[(int)").append(T_DIR).append("]);\n");
        }
    }
}