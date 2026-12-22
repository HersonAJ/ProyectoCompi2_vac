package com.example.stack_over_pig2.comun.c3d.generador;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.expr.AccesoArray;
import com.example.stack_over_pig2.comun.expr.AccesoAtributo;
import com.example.stack_over_pig2.comun.expr.Identificador;
import com.example.stack_over_pig2.piglatin.c3d.lugares.Lugar;
import com.example.stack_over_pig2.piglatin.c3d.lugares.LugarCampo;
import com.example.stack_over_pig2.piglatin.c3d.lugares.LugarElemento;
import com.example.stack_over_pig2.piglatin.c3d.lugares.LugarVariable;

import java.util.Optional;

/** Convierte una expresión del AST en un lugar (variable, elemento o campo), evaluando base e índice una sola vez. */
public class ResolvedorLugares {

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresiones expresiones;
    private final ResolvedorCampos campos;

    public ResolvedorLugares(CuerpoFuncion cuerpo, GeneradorExpresiones expresiones, ResolvedorCampos campos) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
        this.campos = campos;
    }

    public Lugar resolver(NodoExprComun expr) {
        return switch (expr) {
            case Identificador id -> identificador(id);
            case AccesoArray a -> elemento(a);
            case AccesoAtributo a -> campo(a);
            default -> throw new IllegalStateException(
                    "C3D: no se puede asignar a " + expr.getClass().getSimpleName());
        };
    }

    /** Local o parámetro primero; si no existe, un atributo de la clase actual (el 'this.' implícito de Z). */
    private Lugar identificador(Identificador id) {
        Optional<Variable> local = cuerpo.nombres().resolver(id.nombre());
        if (local.isPresent()) return new LugarVariable(local.get());

        String clase = cuerpo.claseActual();
        if (clase != null) {
            var campo = campos.buscar(clase, id.nombre());
            if (campo.isPresent()) return new LugarCampo(expresiones.variable("this"), id.nombre(), campo.get().tipo());
        }
        throw new IllegalStateException("C3D: la variable '" + id.nombre() + "' no está declarada en esta función");
    }

    private Lugar elemento(AccesoArray a) {
        Operando arreglo = expresiones.generar(a.arreglo());
        Operando indice = expresiones.generar(a.indice());
        String tipo = arreglo.tipo();
        if (!tipo.endsWith("[]")) throw new IllegalStateException("C3D: '" + arreglo.texto() + "' no es un arreglo");
        return new LugarElemento(arreglo, indice, tipo.substring(0, tipo.length() - 2));
    }

    private Lugar campo(AccesoAtributo a) {
        Operando objeto = expresiones.generar(a.objeto());
        var campo = campos.buscar(objeto.tipo(), a.atributo()).orElseThrow(() -> new IllegalStateException(
                "C3D: '" + objeto.tipo() + "' no tiene el campo '" + a.atributo() + "'"));
        return new LugarCampo(objeto, a.atributo(), campo.tipo());
    }
}