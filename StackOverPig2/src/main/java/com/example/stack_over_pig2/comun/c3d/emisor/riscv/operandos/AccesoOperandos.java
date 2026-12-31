package com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.MarcoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.Tamanos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

// Lleva un operando a un registro y guarda un registro en su destino.
// Convierte entre entero y decimal cuando el tipo lo pide. Reserva t2, t6 y ft2.
public class AccesoOperandos {

    private final ContextoRiscV ctx;
    private final EscritorAsm asm;
    private final MarcoRiscV marco;

    public AccesoOperandos(ContextoRiscV ctx, MarcoRiscV marco) {
        this.ctx = ctx;
        this.asm = ctx.asm();
        this.marco = marco;
    }

    public static boolean esDecimal(Operando op) {
        return TiposCanonicos.DECIMAL.equals(op.tipo());
    }

    public void cargar(String registro, Operando op) {
        if (esDecimal(op)) {
            cargarDecimal("ft2", op);
            asm.instruccion("fcvt.w.d " + registro + ", ft2, rtz");
        } else if (op instanceof Literal lit && TiposCanonicos.TEXTO.equals(lit.tipo())) {
            asm.instruccion("la " + registro + ", " + ctx.datos().texto(String.valueOf(lit.valor())));
        } else if (op instanceof Literal lit) {
            asm.instruccion("li " + registro + ", " + valorDe(lit));
        } else {
            String instruccion = Tamanos.de(op.tipo()) == 1 ? "lbu" : "lw";
            acceder(instruccion, registro, marco.offsetDe(op));
        }
    }

    // Deja en el registro la direccion de "true" o de "false".
    public void cargarBooleanoComoTexto(String registro, Operando op) {
        String fin = ctx.nuevaEtiqueta("bool");
        cargar("t0", op);
        asm.instruccion("la " + registro + ", " + ctx.datos().texto("true"));
        asm.instruccion("bnez t0, " + fin);
        asm.instruccion("la " + registro + ", " + ctx.datos().texto("false"));
        asm.etiqueta(fin);
    }

    public void cargarDecimal(String registro, Operando op) {
        if (!esDecimal(op)) {
            cargar("t2", op);
            asm.instruccion("fcvt.d.w " + registro + ", t2");
        } else if (op instanceof Literal lit) {
            asm.instruccion("la t6, " + ctx.datos().decimal(String.valueOf(lit.valor())));
            asm.instruccion("fld " + registro + ", 0(t6)");
        } else {
            acceder("fld", registro, marco.offsetDe(op));
        }
    }

    public void guardar(String registro, Operando destino) {
        if (esDecimal(destino)) {
            asm.instruccion("fcvt.d.w ft2, " + registro);
            acceder("fsd", "ft2", marco.offsetDe(destino));
        } else {
            String instruccion = Tamanos.de(destino.tipo()) == 1 ? "sb" : "sw";
            acceder(instruccion, registro, marco.offsetDe(destino));
        }
    }

    public void guardarDecimal(String registro, Operando destino) {
        if (esDecimal(destino)) {
            acceder("fsd", registro, marco.offsetDe(destino));
        } else {
            asm.instruccion("fcvt.w.d t2, " + registro + ", rtz");
            guardar("t2", destino);
        }
    }

    public void asignar(Operando destino, Operando valor) {
        if (esDecimal(destino)) {
            cargarDecimal("ft0", valor);
            guardarDecimal("ft0", destino);
        } else {
            cargar("t0", valor);
            guardar("t0", destino);
        }
    }

    // Una mitad (0 o 4) de un decimal: asi viaja en los registros enteros.
    public void cargarPalabra(String registro, Operando op, int mitad) {
        acceder("lw", registro, marco.offsetDe(op) + mitad);
    }

    public void guardarPalabra(String registro, Operando op, int mitad) {
        acceder("sw", registro, marco.offsetDe(op) + mitad);
    }

    // Los offsets van de -2048 a 2047; si es menor se calcula la direccion.
    private void acceder(String instruccion, String registro, int offset) {
        if (offset >= -2048) {
            asm.instruccion(instruccion + " " + registro + ", " + offset + "(fp)");
            return;
        }
        asm.instruccion("li t6, " + offset);
        asm.instruccion("add t6, fp, t6");
        asm.instruccion(instruccion + " " + registro + ", 0(t6)");
    }

    private String valorDe(Literal lit) {
        if (TiposCanonicos.TEXTO.equals(lit.tipo())) {
            throw new UnsupportedOperationException("RISC-V: las cadenas son de la fase 4");
        }
        if (TiposCanonicos.BOOLEANO.equals(lit.tipo())) return Boolean.TRUE.equals(lit.valor()) ? "1" : "0";
        if (TiposCanonicos.NULO.equals(lit.tipo())) return "0";
        if (TiposCanonicos.CARACTER.equals(lit.tipo())) return String.valueOf(codigo(String.valueOf(lit.valor())));
        return String.valueOf(lit.valor());
    }

    private int codigo(String s) {
        return switch (s) {
            case "\\n" -> 10;
            case "\\t" -> 9;
            case "\\r" -> 13;
            case "\\0" -> 0;
            case "\\'" -> 39;
            case "\\\\" -> 92;
            default -> s.charAt(0);
        };
    }
}