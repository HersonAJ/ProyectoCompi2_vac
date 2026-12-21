package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.Conversion;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

/** Emite las conversiones de tipo (entero a decimal, cualquiera a texto) cuando un operando no tiene el tipo que se necesita. */
public final class ConversorTipos {

    private ConversorTipos() { }

    public record Par(Operando izquierda, Operando derecha) { }

    public static Operando a(CuerpoFuncion cuerpo, Operando op, String tipoDestino) {
        if (tipoDestino == null || tipoDestino.equals(op.tipo())) return op;
        if (TiposCanonicos.DECIMAL.equals(tipoDestino) && esEnteroLike(op.tipo())) {
            if (op instanceof Literal l && l.valor() instanceof Number n) {
                return new Literal(n.doubleValue(), TiposCanonicos.DECIMAL);
            }
            return convertir(cuerpo, op, TiposCanonicos.DECIMAL);
        }
        if (TiposCanonicos.TEXTO.equals(tipoDestino)) return convertir(cuerpo, op, TiposCanonicos.TEXTO);
        return op;
    }

    /** Si uno de los dos es decimal, el otro se convierte. */
    public static Par igualar(CuerpoFuncion cuerpo, Operando izq, Operando der) {
        boolean decimal = TiposCanonicos.DECIMAL.equals(izq.tipo()) || TiposCanonicos.DECIMAL.equals(der.tipo());
        if (!decimal) return new Par(izq, der);
        return new Par(a(cuerpo, izq, TiposCanonicos.DECIMAL), a(cuerpo, der, TiposCanonicos.DECIMAL));
    }

    private static Temporal convertir(CuerpoFuncion cuerpo, Operando op, String tipo) {
        Temporal t = cuerpo.nuevoTemporal(tipo);
        cuerpo.emitir(new Conversion(t, op));
        return t;
    }

    private static boolean esEnteroLike(String t) {
        return TiposCanonicos.ENTERO.equals(t) || TiposCanonicos.CARACTER.equals(t) || TiposCanonicos.BOOLEANO.equals(t);
    }
}