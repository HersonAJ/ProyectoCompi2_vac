package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.LlamadaConReceptor;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoObjeto;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Temporal;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.ArrayList;
import java.util.List;

/**
 * Llamadas a métodos y constructores. Los métodos no privados se llaman con 'callv' (llamada virtual);
 * constructores, super y métodos privados con 'call' directo, con el objeto como primer argumento.
 */
public class GeneradorLlamadasMetodo {

    private final CuerpoFuncion cuerpo;
    private final CatalogoClases clases;
    private GeneradorExpresiones expresiones;

    public GeneradorLlamadasMetodo(CuerpoFuncion cuerpo, CatalogoClases clases) {
        this.cuerpo = cuerpo;
        this.clases = clases;
    }

    public void conectar(GeneradorExpresiones expresiones) { this.expresiones = expresiones; }

    /** receptor.nombre(args). Devuelve el resultado, o null si el metodo no devuelve nada. */
    public Operando metodo(Operando receptor, String nombre, List<NodoExprComun> argumentos) {
        List<Operando> args = evaluar(argumentos);
        MetodoResuelto m = clases.metodo(receptor.tipo(), nombre, tipos(args)).orElseThrow(() ->
                new IllegalStateException("C3D: no existe el método " + receptor.tipo() + "." + nombre + tipos(args)));
        return emitir(receptor, m, args, m.virtual());
    }

    /** super.nombre(args): siempre directo, sobre 'this'. */
    public Operando metodoDelPadre(String nombre, List<NodoExprComun> argumentos) {
        List<Operando> args = evaluar(argumentos);
        MetodoResuelto m = clases.metodoDelPadre(cuerpo.claseActual(), nombre, tipos(args)).orElseThrow(() ->
                new IllegalStateException("C3D: la superclase de " + cuerpo.claseActual() + " no tiene " + nombre));
        return emitir(expresiones.variable("this"), m, args, false);
    }

    /** 'new Clase(args)': reserva el objeto y llama al constructor. */
    public Temporal nuevoObjeto(String clase, List<NodoExprComun> argumentos) {
        Temporal objeto = cuerpo.nuevoTemporal(clase);
        cuerpo.emitir(new NuevoObjeto(objeto, clase));
        constructor(objeto, clase, argumentos);
        return objeto;
    }

    /** Llama al constructor de 'clase' sobre un objeto ya reservado. */
    public void constructor(Operando objeto, String clase, List<NodoExprComun> argumentos) {
        List<Operando> args = evaluar(argumentos);
        MetodoResuelto c = clases.constructor(clase, tipos(args)).orElseThrow(() ->
                new IllegalStateException("C3D: no existe un constructor de " + clase + tipos(args)));
        emitir(objeto, c, args, false);
    }

    /** super(args): constructor del padre sobre 'this'. */
    public void superConstructor(List<NodoExprComun> argumentos) {
        String padre = clases.padre(cuerpo.claseActual()).orElseThrow(() ->
                new IllegalStateException("C3D: " + cuerpo.claseActual() + " no tiene superclase"));
        constructor(expresiones.variable("this"), padre, argumentos);
    }

    private Operando emitir(Operando receptor, MetodoResuelto m, List<Operando> args, boolean virtual) {
        List<Operando> convertidos = new ArrayList<>();
        for (int i = 0; i < args.size(); i++) {
            convertidos.add(ConversorTipos.a(cuerpo, args.get(i), m.tiposParametros().get(i)));
        }
        Temporal destino = TiposCanonicos.VACIO.equals(m.tipoRetorno()) ? null : cuerpo.nuevoTemporal(m.tipoRetorno());
        if (virtual) {
            cuerpo.emitir(new LlamadaConReceptor(destino, receptor, m.funcion(), convertidos, true));
        } else {
            List<Operando> todos = new ArrayList<>();
            todos.add(receptor);
            todos.addAll(convertidos);
            cuerpo.emitir(new Llamada(destino, m.funcion(), todos));
        }
        return destino;
    }

    private List<Operando> evaluar(List<NodoExprComun> fuente) {
        List<Operando> r = new ArrayList<>();
        for (NodoExprComun e : fuente) r.add(expresiones.generar(e));
        return r;
    }

    private List<String> tipos(List<Operando> args) { return args.stream().map(Operando::tipo).toList(); }
}