package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaElemento;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoArreglo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.ReservaEstructura;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.generador.ConversorTipos;
import com.example.stack_over_pig2.comun.c3d.generador.CopiadorArreglos;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.InstanciaObjetoP;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.LiteralNuloP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.DeclaracionArregloP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.DeclaracionStructP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.DeclaracionVariableP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.DefinicionEstructura;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.ArrayList;
import java.util.List;

/** esto x : tipo valor;   series a[N] : tipo {...};   esto s : Estructura {...}; */
public class GeneradorDeclaracionesPig {

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresionesPig expresiones;
    private final TablaSimbolosPig tabla;

    public GeneradorDeclaracionesPig(CuerpoFuncion cuerpo, GeneradorExpresionesPig expresiones, TablaSimbolosPig tabla) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
        this.tabla = tabla;
    }

    public void variable(DeclaracionVariableP d) {
        if (d.inicializacion() instanceof InstanciaObjetoP || d.inicializacion() instanceof LiteralNuloP) {
            throw new UnsupportedOperationException("Pig C3D: los objetos van en el paso de clases");
        }
        // el inicializador se genera antes de declarar el nombre
        Operando valor = d.inicializacion() == null ? null : expresiones.generar(d.inicializacion());
        String tipo = d.tipo() != null ? TiposCanonicos.canonico(d.tipo()) : valor.tipo();
        Variable v = cuerpo.nombres().declarar(d.nombre(), tipo);
        Operando inicial = valor == null ? valorPorDefecto(tipo) : ConversorTipos.a(cuerpo, valor, tipo);
        cuerpo.emitir(new AsignacionVariable(v, inicial));
    }

    /** El arreglo nace con todos los elementos en cero; solo se escriben los que traen valor. */
    public void arreglo(DeclaracionArregloP d) {
        String elemento = TiposCanonicos.canonico(d.tipo());
        List<Operando> valores = new ArrayList<>();
        for (NodoExprComun e : d.inicializacion()) valores.add(expresiones.generar(e));

        Variable v = cuerpo.nombres().declarar(d.nombre(), elemento + "[]");
        cuerpo.emitir(new NuevoArreglo(v, elemento, new Literal(d.tamano(), TiposCanonicos.ENTERO)));
        for (int i = 0; i < valores.size(); i++) {
            cuerpo.emitir(new GuardaElemento(v, new Literal(i, TiposCanonicos.ENTERO),
                    ConversorTipos.a(cuerpo, valores.get(i), elemento)));
        }
    }

    /** Los valores se asignan en el orden de los campos; los que faltan quedan en cero. */
    public void estructura(DeclaracionStructP d) {
        DefinicionEstructura def = tabla.buscarEstructura(d.tipo()).orElseThrow(() ->
                new IllegalStateException("Pig C3D: estructura no encontrada: " + d.tipo()));
        List<Operando> valores = new ArrayList<>();
        for (NodoExprComun e : d.inicializacion()) valores.add(expresiones.generar(e));

        Variable v = cuerpo.nombres().declarar(d.nombre(), d.tipo());
        cuerpo.emitir(new ReservaEstructura(v, d.tipo()));

        List<String> campos = new ArrayList<>(def.atributos().keySet());
        for (int i = 0; i < valores.size() && i < campos.size(); i++) {
            String campo = campos.get(i);
            String tipo = TiposCanonicos.canonico(def.atributos().get(campo));
            if (def.dimensionesDe(campo) > 0) {
                var dentro = cuerpo.nuevoTemporal(tipo + "[]");           // el arreglo que vive dentro de la estructura
                cuerpo.emitir(new CargaCampo(dentro, v, campo));
                CopiadorArreglos.copiar(cuerpo, dentro, valores.get(i), def.tamanoDe(campo), tipo);
            } else {
                cuerpo.emitir(new GuardaCampo(v, campo, ConversorTipos.a(cuerpo, valores.get(i), tipo)));
            }
        }
    }

    private Operando valorPorDefecto(String tipo) {
        return switch (tipo) {
            case TiposCanonicos.DECIMAL -> new Literal(0.0, tipo);
            case TiposCanonicos.CARACTER -> new Literal("\\0", tipo);
            case TiposCanonicos.BOOLEANO -> new Literal(false, tipo);
            case TiposCanonicos.TEXTO -> new Literal("", tipo);
            default -> new Literal(0, TiposCanonicos.ENTERO);
        };
    }
}