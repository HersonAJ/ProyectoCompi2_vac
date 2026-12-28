package com.example.stack_over_pig2.comun.c3d.emisor.c.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.TraductorOperandos;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;

// Etiquetas, saltos y saltos condicionales.
public class EmisorControlFlujo {

    private final ContextoEmision ctx;
    private final TraductorOperandos traductor;

    public EmisorControlFlujo(ContextoEmision ctx, TraductorOperandos traductor) {
        this.ctx = ctx;
        this.traductor = traductor;
    }

    // Etiqueta. Ej: L1:
    public void emitirEtiqueta(Etiqueta et) {
        ctx.salida().append("  L").append(et.numero()).append(":\n");
    }
    // Salto incondicional. Ej: goto L1;
    public void emitirSalto(Salto s) {
        ctx.salida().append("    goto L").append(s.etiqueta()).append(";\n");
    }

    // Salto condicional. Ej: if (x < 10) goto L2;
    public void emitirSaltoCondicional(SaltoCondicional sc, FuncionC3D f) {
        ctx.salida().append("    if (").append(traductor.expr(sc.izquierda(), f)).append(" ").append(sc.operador()).append(" ")
                .append(traductor.expr(sc.derecha(), f)).append(") goto L").append(sc.etiqueta()).append(";\n");
    }
}