package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Etiqueta;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.Salto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.control.SaltoCondicional;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.CompararTexto;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.List;

/**
 * elegir / switch: primero todas las comparaciones, luego los cuerpos en orden.
 * Un caso sin 'romper' sigue al caso siguiente, igual que en C y Java.
 */
public class GeneradorSwitch {

    public record Caso(NodoExprComun valor, List<NodoSentenciaComun> cuerpo) { }

    private static final Literal FALSO = new Literal(false, TiposCanonicos.BOOLEANO);

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresiones expresiones;
    private GeneradorBloque bloques;

    public GeneradorSwitch(CuerpoFuncion cuerpo, GeneradorExpresiones expresiones) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
    }

    public void conectar(GeneradorBloque bloques) { this.bloques = bloques; }

    /** 'porDefecto' puede ser null. */
    public void generar(NodoExprComun expresion, List<Caso> casos, List<NodoSentenciaComun> porDefecto) {
        Operando seleccion = expresiones.generar(expresion);
        int fin = cuerpo.nuevaEtiqueta();

        int[] etiquetasCaso = new int[casos.size()];
        for (int i = 0; i < casos.size(); i++) {
            etiquetasCaso[i] = cuerpo.nuevaEtiqueta();
            saltarSiIgual(seleccion, expresiones.generar(casos.get(i).valor()), etiquetasCaso[i]);
        }
        int etiquetaDefault = porDefecto != null ? cuerpo.nuevaEtiqueta() : fin;
        cuerpo.emitir(new Salto(etiquetaDefault));

        cuerpo.entrarSwitch(fin);
        for (int i = 0; i < casos.size(); i++) {
            cuerpo.emitir(new Etiqueta(etiquetasCaso[i]));
            bloqueEnScope(casos.get(i).cuerpo());
        }
        if (porDefecto != null) {
            cuerpo.emitir(new Etiqueta(etiquetaDefault));
            bloqueEnScope(porDefecto);
        }
        cuerpo.salirSwitch();
        cuerpo.emitir(new Etiqueta(fin));
    }

    private void saltarSiIgual(Operando seleccion, Operando valor, int etiqueta) {
        if (TiposCanonicos.TEXTO.equals(seleccion.tipo())) {
            Temporal iguales = cuerpo.nuevoTemporal(TiposCanonicos.BOOLEANO);
            cuerpo.emitir(new CompararTexto(iguales, seleccion, valor));
            cuerpo.emitir(new SaltoCondicional(iguales, "!=", FALSO, etiqueta));
            return;
        }
        cuerpo.emitir(new SaltoCondicional(seleccion, "==", valor, etiqueta));
    }

    private void bloqueEnScope(List<NodoSentenciaComun> sentencias) {
        cuerpo.nombres().entrarScope();
        bloques.generarBloque(sentencias);
        cuerpo.nombres().salirScope();
    }
}