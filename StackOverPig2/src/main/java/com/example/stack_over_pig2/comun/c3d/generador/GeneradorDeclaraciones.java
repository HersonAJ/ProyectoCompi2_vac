package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoArreglo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.ReservaEstructura;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.CampoC3D;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.ArrayList;
import java.util.List;

/** Declaración de variables, arreglos, matrices y estructuras. Los inicializadores se evalúan antes de declarar el nombre. */
public class GeneradorDeclaraciones {

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresiones expresiones;
    private final ResolvedorCampos campos;

    public GeneradorDeclaraciones(CuerpoFuncion cuerpo, GeneradorExpresiones expresiones, ResolvedorCampos campos) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
        this.campos = campos;
    }

    /** 'tipo' puede ser null (Pig infiere el tipo del valor); 'inicializacion' puede ser null. */
    public void variable(String tipo, String nombre, NodoExprComun inicializacion) {
        Operando valor = inicializacion == null ? null : expresiones.generar(inicializacion);
        String t = tipo != null ? TiposCanonicos.canonico(tipo) : valor.tipo();
        Variable v = cuerpo.nombres().declarar(nombre, t);
        cuerpo.emitir(new AsignacionVariable(v, valor == null ? valorPorDefecto(t) : ConversorTipos.a(cuerpo, valor, t)));
    }

    /** El arreglo nace con todos los elementos en cero; solo se escriben los que traen valor. */
    public void arreglo(String tipo, String nombre, int tamano, List<NodoExprComun> inicializacion) {
        String elemento = TiposCanonicos.canonico(tipo);
        List<Operando> valores = evaluar(inicializacion);
        Variable v = cuerpo.nombres().declarar(nombre, elemento + "[]");
        cuerpo.emitir(new NuevoArreglo(v, elemento, new Literal(tamano, TiposCanonicos.ENTERO)));
        for (int i = 0; i < valores.size(); i++) {
            cuerpo.emitir(new GuardaElemento(v, new Literal(i, TiposCanonicos.ENTERO),
                    ConversorTipos.a(cuerpo, valores.get(i), elemento)));
        }
    }

    /** Matriz = arreglo de filas. Un ciclo reserva cada fila; 'inicializacion' puede ser null. */
    public void matriz(String tipo, String nombre, int filas, int columnas, List<List<NodoExprComun>> inicializacion) {
        String elemento = TiposCanonicos.canonico(tipo);
        List<List<Operando>> valores = new ArrayList<>();
        if (inicializacion != null) for (List<NodoExprComun> fila : inicializacion) valores.add(evaluar(fila));

        Operando reservada = ReservaArreglos.reservar(cuerpo, elemento, List.<Operando>of(
                new Literal(filas, TiposCanonicos.ENTERO), new Literal(columnas, TiposCanonicos.ENTERO)));
        Variable m = cuerpo.nombres().declarar(nombre, elemento + "[][]");
        cuerpo.emitir(new AsignacionVariable(m, reservada));

        for (int i = 0; i < valores.size(); i++) {
            Temporal filaI = cuerpo.nuevoTemporal(elemento + "[]");
            cuerpo.emitir(new CargaElemento(filaI, m, new Literal(i, TiposCanonicos.ENTERO)));
            for (int j = 0; j < valores.get(i).size(); j++) {
                cuerpo.emitir(new GuardaElemento(filaI, new Literal(j, TiposCanonicos.ENTERO),
                        ConversorTipos.a(cuerpo, valores.get(i).get(j), elemento)));
            }
        }
    }

    /** Los valores se asignan en el orden de los campos; los que faltan quedan en cero. Un arreglo del campo se copia por valor. */
    public void estructura(String tipoEstructura, String nombre, List<NodoExprComun> inicializacion) {
        EstructuraC3D def = campos.estructura(tipoEstructura).orElseThrow(() ->
                new IllegalStateException("C3D: estructura no encontrada: " + tipoEstructura));
        List<Operando> valores = evaluar(inicializacion);

        Variable v = cuerpo.nombres().declarar(nombre, tipoEstructura);
        cuerpo.emitir(new ReservaEstructura(v, tipoEstructura));

        for (int i = 0; i < valores.size() && i < def.campos().size(); i++) {
            CampoC3D campo = def.campos().get(i);
            if (campo.tipo().endsWith("[]")) {
                String elemento = campo.tipo().substring(0, campo.tipo().length() - 2);
                Temporal dentro = cuerpo.nuevoTemporal(campo.tipo());   // el arreglo que vive dentro de la estructura
                cuerpo.emitir(new CargaCampo(dentro, v, campo.nombre()));
                CopiadorArreglos.copiar(cuerpo, dentro, valores.get(i), campo.tamano(), elemento);
            } else {
                cuerpo.emitir(new GuardaCampo(v, campo.nombre(), ConversorTipos.a(cuerpo, valores.get(i), campo.tipo())));
            }
        }
    }

    private List<Operando> evaluar(List<NodoExprComun> expresionesFuente) {
        List<Operando> valores = new ArrayList<>();
        if (expresionesFuente != null) for (NodoExprComun e : expresionesFuente) valores.add(expresiones.generar(e));
        return valores;
    }

    private Operando valorPorDefecto(String tipo) {
        return switch (tipo) {
            case TiposCanonicos.ENTERO -> new Literal(0, tipo);
            case TiposCanonicos.DECIMAL -> new Literal(0.0, tipo);
            case TiposCanonicos.CARACTER -> new Literal("\\0", tipo);
            case TiposCanonicos.BOOLEANO -> new Literal(false, tipo);
            case TiposCanonicos.TEXTO -> new Literal("", tipo);
            default -> new Literal(null, TiposCanonicos.NULO);
        };
    }

}