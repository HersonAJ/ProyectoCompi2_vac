package com.example.stack_over_pig2.comun.c3d.emisor.c.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.CompararTexto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.Concatenar;
import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.emisor.c.analisis.AnalizadorOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.TraductorOperandos;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import static com.example.stack_over_pig2.comun.c3d.emisor.c.Nombres.*;

// Cadenas en el heap: literales, concatenacion y comparacion.
public class EmisorTexto {

    private final ContextoEmision ctx;
    private final TraductorOperandos traductor;
    private final AnalizadorOperandos analizador;

    public EmisorTexto(ContextoEmision ctx, TraductorOperandos traductor, AnalizadorOperandos analizador) {
        this.ctx = ctx;
        this.traductor = traductor;
        this.analizador = analizador;
    }

    // Recorre programa y asigna nombre a cada literal de texto distinto.  "hola" → lit_t0, "mundo" → lit_t1.
    public void reservarLiteralesTexto(ProgramaC3D programa) {
        Set<String> textos = new LinkedHashSet<>();
        for (FuncionC3D f : programa.funciones()) {
            for (Cuarteta c : f.cuartetas()) {
                for (Operando op : analizador.operandosDe(c)) {
                    if (op instanceof Literal lit && TiposCanonicos.TEXTO.equals(lit.tipo())) {
                        textos.add(String.valueOf(lit.valor()));
                    }
                }
            }
        }
        int n = 0;
        for (String texto : textos) ctx.literalesTexto().put(texto, "lit_t" + n++);
    }

    // Reserva literales en heap  lit_t0 = H; heap[H]=104; H++; ...; heap[H]=-1; H++.
    public void emitirReservaLiteralesTexto() {
        StringBuilder out = ctx.salida();
        if (ctx.literalesTexto().isEmpty()) return;
        for (Map.Entry<String, String> e : ctx.literalesTexto().entrySet()) {
            String texto = e.getKey();
            String temp = e.getValue();
            out.append("    ").append(temp).append(" = ").append(H).append(";\n");
            for (char ch : texto.toCharArray()) {
                out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append((int) ch).append(";\n");
                out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
            }
            out.append("    ").append(HEAP).append("[(int)").append(H).append("] = -1;\n");
            out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        }
    }

    // Concatena dos cadenas en heap  t_concat=H; recorre izq; recorre der; heap[H]=-1; H++; destino=t_concat.
    public void emitirConcatenar(Concatenar c, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        int n = ctx.nuevaEtiquetaAux();
        String tDest = "t_concat";
        out.append("    ").append(tDest).append(" = ").append(H).append(";\n");
        out.append("    ").append(T_IZQ).append(" = ").append(traductor.expr(c.izquierda(), f)).append(";\n");
        out.append("  L_concat_izq_").append(n).append(":\n");
        out.append("    ").append(T_CAR).append(" = ").append(HEAP).append("[(int)").append(T_IZQ).append("];\n");
        out.append("    if (").append(T_CAR).append(" == -1) goto L_concat_izq_fin_").append(n).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append(T_CAR).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        out.append("    ").append(T_IZQ).append(" = ").append(T_IZQ).append(" + 1;\n");
        out.append("    goto L_concat_izq_").append(n).append(";\n");
        out.append("  L_concat_izq_fin_").append(n).append(":\n");
        out.append("    ").append(T_DER).append(" = ").append(traductor.expr(c.derecha(), f)).append(";\n");
        out.append("  L_concat_der_").append(n).append(":\n");
        out.append("    ").append(T_CAR).append(" = ").append(HEAP).append("[(int)").append(T_DER).append("];\n");
        out.append("    if (").append(T_CAR).append(" == -1) goto L_concat_der_fin_").append(n).append(";\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = ").append(T_CAR).append(";\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        out.append("    ").append(T_DER).append(" = ").append(T_DER).append(" + 1;\n");
        out.append("    goto L_concat_der_").append(n).append(";\n");
        out.append("  L_concat_der_fin_").append(n).append(":\n");
        out.append("    ").append(HEAP).append("[(int)").append(H).append("] = -1;\n");
        out.append("    ").append(H).append(" = ").append(H).append(" + 1;\n");
        traductor.asignar(c.destino(), tDest, f);
    }

    // Compara dos cadenas carácter a carácter.  t_cmp=1 si iguales, 0 si distintas; destino=t_cmp.
    public void emitirCompararTexto(CompararTexto c, FuncionC3D f) {
        StringBuilder out = ctx.salida();
        int n = ctx.nuevaEtiquetaAux();
        String tCmp = "t_cmp";
        out.append("    ").append(T_IZQ).append(" = ").append(traductor.expr(c.izquierda(), f)).append(";\n");
        out.append("    ").append(T_DER).append(" = ").append(traductor.expr(c.derecha(), f)).append(";\n");
        out.append("  L_cmp_").append(n).append(":\n");
        out.append("    ").append(T_C1).append(" = ").append(HEAP).append("[(int)").append(T_IZQ).append("];\n");
        out.append("    ").append(T_C2).append(" = ").append(HEAP).append("[(int)").append(T_DER).append("];\n");
        out.append("    if (").append(T_C1).append(" != ").append(T_C2).append(") goto L_cmp_no_").append(n).append(";\n");
        out.append("    if (").append(T_C1).append(" == -1) goto L_cmp_si_").append(n).append(";\n");
        out.append("    ").append(T_IZQ).append(" = ").append(T_IZQ).append(" + 1;\n");
        out.append("    ").append(T_DER).append(" = ").append(T_DER).append(" + 1;\n");
        out.append("    goto L_cmp_").append(n).append(";\n");
        out.append("  L_cmp_si_").append(n).append(":\n");
        out.append("    ").append(tCmp).append(" = 1;\n");
        out.append("    goto L_cmp_fin_").append(n).append(";\n");
        out.append("  L_cmp_no_").append(n).append(":\n");
        out.append("    ").append(tCmp).append(" = 0;\n");
        out.append("  L_cmp_fin_").append(n).append(":\n");
        traductor.asignar(c.destino(), tCmp, f);
    }
}