package com.example.stack_over_pig2.comun.c3d.emisor.c.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.Conversion;
import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.TraductorOperandos;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import static com.example.stack_over_pig2.comun.c3d.emisor.c.Nombres.*;

// Convierte caracter, entero, booleano o decimal en una cadena del heap (terminada en -1).
public class EmisorConversionCadena {

    private final ContextoEmision ctx;
    private final TraductorOperandos traductor;

    public EmisorConversionCadena(ContextoEmision ctx, TraductorOperandos traductor) {
        this.ctx = ctx;
        this.traductor = traductor;
    }

    // Convierte número/char/bool a cadena en heap. Ej: 42 → heap[H]=52;H++;heap[H]=50;H++;heap[H]=-1;H++; destino=t_concat.
    public void emitir(Conversion c, FuncionC3D f) {
        String valor = traductor.expr(c.fuente(), f);
        String tipo = c.fuente().tipo();

        linea("t_concat = " + H + ";");
        if (TiposCanonicos.CARACTER.equals(tipo)) {
            guardarCaracter(valor);
        } else if (TiposCanonicos.DECIMAL.equals(tipo)) {
            decimal(valor);
        } else if (TiposCanonicos.BOOLEANO.equals(tipo)) {
            booleano(valor);
        } else {
            entero(valor);
        }
        guardarCaracter("-1");
        traductor.asignar(c.destino(), "t_concat", f);
    }

    // Entero: signo + dígitos. Ej: 42 → "42".
    private void entero(String valor) {
        int n = ctx.nuevaEtiquetaAux();
        linea("t_num = (int)(" + valor + ");");
        signo(n);
        buscarDivisor(n);
        escribirDigitos("L_num_" + n);
    }

    // Decimal: parte entera + '.' + 6 decimales. Ej: 3.14 → "3.140000".
    private void decimal(String valor) {
        int n = ctx.nuevaEtiquetaAux();
        linea("t_num = " + valor + ";");
        signo(n);
        linea("t_frac = (int)((t_num - (int)t_num) * 1000000 + 0.5);");
        linea("t_num = (int)t_num;");
        linea("if (t_frac < 1000000) goto L_red_" + n + ";");
        linea("t_num = t_num + 1;");
        linea("t_frac = 0;");
        etiqueta("L_red_" + n);
        buscarDivisor(n);
        escribirDigitos("L_ent_" + n);
        guardarCaracter("46"); // '.'
        linea("t_num = t_frac;");
        linea("t_div = 100000;");
        escribirDigitos("L_dec_" + n);
    }

    // Signo: si negativo escribe '-' y niega. Ej: -5 → '-', t_num=5.
    private void signo(int n) {
        linea("if (t_num >= 0) goto L_pos_" + n + ";");
        guardarCaracter("45");
        linea("t_num = 0 - t_num;");
        etiqueta("L_pos_" + n);
    }

    // Potencia de 10 del primer dígito. Ej: 42 → t_div=10.
    private void buscarDivisor(int n) {
        linea("t_div = 1;");
        etiqueta("L_div_" + n);
        linea("if ((int)t_num / (int)t_div < 10) goto L_div_fin_" + n + ";");
        linea("t_div = t_div * 10;");
        linea("goto L_div_" + n + ";");
        etiqueta("L_div_fin_" + n);
    }

    // Bucle que escribe dígitos. Ej: 42 → '4','2'.
    private void escribirDigitos(String nombre) {
        etiqueta(nombre);
        linea("t_dig = (int)t_num / (int)t_div % 10;");
        guardarCaracter("48 + t_dig");
        linea("t_div = (int)t_div / 10;");
        linea("if (t_div > 0) goto " + nombre + ";");
    }

    // Guarda carácter en heap. Ej: heap[H]=48+t_dig; H++.
    private void guardarCaracter(String valor) {
        linea(HEAP + "[(int)" + H + "] = " + valor + ";");
        linea(H + " = " + H + " + 1;");
    }

    // Escribe "true" o "false" en el heap; el -1 final lo pone emitir().
    private void booleano(String valor) {
        int n = ctx.nuevaEtiquetaAux();
        linea("if (" + valor + " == 0) goto L_falso_" + n + ";");
        for (char c : "verum".toCharArray()) guardarCaracter(String.valueOf((int) c));
        linea("goto L_bool_fin_" + n + ";");
        etiqueta("L_falso_" + n);
        for (char c : "falsus".toCharArray()) guardarCaracter(String.valueOf((int) c));
        etiqueta("L_bool_fin_" + n);
    }

    private void linea(String texto) {
        ctx.salida().append("    ").append(texto).append("\n");
    }

    private void etiqueta(String nombre) {
        ctx.salida().append("  ").append(nombre).append(":\n");
    }
}