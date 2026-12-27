package com.example.stack_over_pig2.comun.c3d.emisor.c.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionUnaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.Conversion;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.TraductorOperandos;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

// Asignaciones, operaciones aritmeticas y conversiones.
public class EmisorOperaciones {

    private final TraductorOperandos traductor;

    private final EmisorConversionCadena aCadena;

    public EmisorOperaciones(TraductorOperandos traductor, EmisorConversionCadena aCadena) {
        this.traductor = traductor;
        this.aCadena = aCadena;
    }

    public void emitirAsignacion(AsignacionVariable a, FuncionC3D f) {
        traductor.asignar(a.destino(), traductor.expr(a.valor(), f), f);
    }

    public void emitirBinaria(OperacionBinaria b, FuncionC3D f) {
        String izq = traductor.expr(b.izquierda(), f);
        String der = traductor.expr(b.derecha(), f);
        if ("%".equals(b.operador())) {
            izq = "(int)(" + izq + ")";
            der = "(int)(" + der + ")";
        }
        traductor.asignar(b.destino(), izq + " " + b.operador() + " " + der, f);
    }

    public void emitirUnaria(OperacionUnaria u, FuncionC3D f) {
        traductor.asignar(u.destino(), u.operador() + traductor.expr(u.operando(), f), f);
    }

    public void emitirConversion(Conversion c, FuncionC3D f) {
        // Hacia texto no basta un cast: hay que construir la cadena en el heap.
        if (TiposCanonicos.TEXTO.equals(c.destino().tipo())
                && !TiposCanonicos.TEXTO.equals(c.fuente().tipo())) {
            aCadena.emitir(c, f);
            return;
        }
        String exprValor = "(" + tipoC(c.destino().tipo()) + ") " + traductor.expr(c.fuente(), f);
        traductor.asignar(c.destino(), exprValor, f);
    }

    // Tipo C equivalente para un tipo canonico.
    private String tipoC(String tipo) {
        if (tipo == null) return "float";
        return switch (tipo) {
            case TiposCanonicos.ENTERO -> "int";
            case TiposCanonicos.DECIMAL -> "float";
            case TiposCanonicos.CARACTER -> "char";
            case TiposCanonicos.BOOLEANO -> "int";
            case TiposCanonicos.TEXTO -> "float";
            case TiposCanonicos.VACIO -> "void";
            case TiposCanonicos.NULO -> "float";
            default -> "float";
        };
    }
}