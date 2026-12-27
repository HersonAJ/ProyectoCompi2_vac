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

    public void emitir(Conversion c, FuncionC3D f) {
        String valor = traductor.expr(c.fuente(), f);
        String tipo = c.fuente().tipo();

        linea("t_concat = " + H + ";");
        if (TiposCanonicos.CARACTER.equals(tipo)) {
            guardarCaracter(valor);
        } else if (TiposCanonicos.DECIMAL.equals(tipo)) {
            decimal(valor);
        } else {
            entero(valor);
        }
        guardarCaracter("-1");
        traductor.asignar(c.destino(), "t_concat", f);
    }

    private void entero(String valor) {
        int n = ctx.nuevaEtiquetaAux();
        linea("t_num = (int)(" + valor + ");");
        signo(n);
        buscarDivisor(n);
        escribirDigitos("L_num_" + n);
    }

    // Parte entera, punto y 6 decimales (igual que %f).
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

    // Si es negativo escribe '-' y trabaja con el positivo.
    private void signo(int n) {
        linea("if (t_num >= 0) goto L_pos_" + n + ";");
        guardarCaracter("45");
        linea("t_num = 0 - t_num;");
        etiqueta("L_pos_" + n);
    }

    // Deja en t_div la potencia de 10 del primer digito.
    private void buscarDivisor(int n) {
        linea("t_div = 1;");
        etiqueta("L_div_" + n);
        linea("if ((int)t_num / (int)t_div < 10) goto L_div_fin_" + n + ";");
        linea("t_div = t_div * 10;");
        linea("goto L_div_" + n + ";");
        etiqueta("L_div_fin_" + n);
    }

    // Ciclo que guarda un digito por vuelta, de izquierda a derecha.
    private void escribirDigitos(String nombre) {
        etiqueta(nombre);
        linea("t_dig = (int)t_num / (int)t_div % 10;");
        guardarCaracter("48 + t_dig");
        linea("t_div = (int)t_div / 10;");
        linea("if (t_div > 0) goto " + nombre + ";");
    }

    private void guardarCaracter(String valor) {
        linea(HEAP + "[(int)" + H + "] = " + valor + ";");
        linea(H + " = " + H + " + 1;");
    }

    private void linea(String texto) {
        ctx.salida().append("    ").append(texto).append("\n");
    }

    private void etiqueta(String nombre) {
        ctx.salida().append("  ").append(nombre).append(":\n");
    }
}