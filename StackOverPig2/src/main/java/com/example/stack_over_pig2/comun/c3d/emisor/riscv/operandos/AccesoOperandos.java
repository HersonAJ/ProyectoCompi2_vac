package com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.MarcoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.Tamanos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.Registros.T6;

// Lleva un operando a un registro y guarda un registro en su destino.
public class AccesoOperandos {

    private final EscritorAsm asm;
    private final MarcoRiscV marco;

    public AccesoOperandos(ContextoRiscV ctx, MarcoRiscV marco) {
        this.asm = ctx.asm();
        this.marco = marco;
    }

    public void cargar(String registro, Operando op) {
        exigirEntero(op);
        if (op instanceof Literal lit) {
            asm.instruccion("li " + registro + ", " + valorDe(lit));
            return;
        }
        String instruccion = Tamanos.de(op.tipo()) == 1 ? "lbu" : "lw";
        acceder(instruccion, registro, marco.offsetDe(op));
    }

    public void guardar(String registro, Operando destino) {
        exigirEntero(destino);
        String instruccion = Tamanos.de(destino.tipo()) == 1 ? "sb" : "sw";
        acceder(instruccion, registro, marco.offsetDe(destino));
    }

    // lw/sw solo admiten offsets desde -2048; si es mayor se calcula la direccion.
    private void acceder(String instruccion, String registro, int offset) {
        if (offset >= -2048) {
            asm.instruccion(instruccion + " " + registro + ", " + offset + "(fp)");
            return;
        }
        asm.instruccion("li " + T6 + ", " + offset);
        asm.instruccion("add " + T6 + ", fp, " + T6);
        asm.instruccion(instruccion + " " + registro + ", 0(" + T6 + ")");
    }

    private void exigirEntero(Operando op) {
        String tipo = op.tipo();
        if (TiposCanonicos.DECIMAL.equals(tipo) || (op instanceof Literal && TiposCanonicos.TEXTO.equals(tipo))) {
            throw new UnsupportedOperationException("RISC-V: tipo aun no soportado: " + tipo + " (" + op.texto() + ")");
        }
    }

    private String valorDe(Literal lit) {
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
