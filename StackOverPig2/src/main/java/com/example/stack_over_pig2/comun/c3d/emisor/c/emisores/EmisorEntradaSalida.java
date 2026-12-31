package com.example.stack_over_pig2.comun.c3d.emisor.c.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.TraductorOperandos;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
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

    // Imprimir. Ej: texto → bucle printf("%c"); decimal → printf("%f"); char → printf("%c"); otro → printf("%d", (int)x); newline → printf("%c", 10).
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
        } else if (TiposCanonicos.BOOLEANO.equals(tipo)) {
            out.append("    printf(\"%s\", ").append(traductor.expr(valor, f)).append(" ? \"verum\" : \"falsus\");\n");
        } else {
            out.append("    printf(\"%d\", (int)").append(traductor.expr(valor, f)).append(");\n");
        }
        if (imp.saltoDeLinea()) out.append("    printf(\"%c\", 10);\n");
    }

    // Leer. Ej: texto → bucle scanf(" %c") hasta LF/CR, guarda en heap con -1; char → scanf(" %c"); otro → scanf("%f") y cast.
    public void emitirLeer(LeerConsola leer, FuncionC3D f) {
        Operando destino = leer.destino();
        String tipo = destino.tipo();
        if (TiposCanonicos.TEXTO.equals(tipo)) {
            leerCadena(destino, f);
        } else if (TiposCanonicos.CARACTER.equals(tipo)) {
            linea("t_lee = 0;");
            linea("scanf(\" %c\", &t_lee);");
            traductor.asignar(destino, "t_lee", f);
        } else {
            linea("t_lee_num = 0;");
            linea("scanf(\"%f\", &t_lee_num);");
            String valor = TiposCanonicos.DECIMAL.equals(tipo) ? "t_lee_num" : "(int)t_lee_num";
            traductor.asignar(destino, valor, f);
        }
    }

    // Lee una linea caracter por caracter y la guarda en el heap terminada en -1.
    private void leerCadena(Operando destino, FuncionC3D f) {
        int n = ctx.nuevaEtiquetaAux();
        linea("t_concat = " + H + ";");
        linea("if (scanf(\" %c\", &t_lee) != 1) goto L_leer_fin_" + n + ";");
        etiqueta("L_leer_" + n);
        linea("if (t_lee == 10) goto L_leer_fin_" + n + ";");
        linea("if (t_lee == 13) goto L_leer_fin_" + n + ";");
        linea(HEAP + "[(int)" + H + "] = t_lee;");
        linea(H + " = " + H + " + 1;");
        linea("if (scanf(\"%c\", &t_lee) == 1) goto L_leer_" + n + ";");
        etiqueta("L_leer_fin_" + n);
        linea(HEAP + "[(int)" + H + "] = -1;");
        linea(H + " = " + H + " + 1;");
        traductor.asignar(destino, "t_concat", f);
    }

    private void linea(String texto) {
        ctx.salida().append("    ").append(texto).append("\n");
    }

    private void etiqueta(String nombre) {
        ctx.salida().append("  ").append(nombre).append(":\n");
    }
}