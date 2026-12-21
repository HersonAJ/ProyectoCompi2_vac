package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.expr.AccesoArray;
import com.example.stack_over_pig2.comun.expr.AccesoAtributo;
import com.example.stack_over_pig2.comun.expr.Identificador;
import com.example.stack_over_pig2.piglatin.c3d.lugares.*;

public class ResolvedorLugares {

    private final CuerpoFuncion cuerpo;
    private final GeneradorExpresionesPig expresiones;
    private final ResolvedorCampos campos;

    public ResolvedorLugares(CuerpoFuncion cuerpo, GeneradorExpresionesPig expresiones, ResolvedorCampos campos) {
        this.cuerpo = cuerpo;
        this.expresiones = expresiones;
        this.campos = campos;
    }

    public Lugar resolver(NodoExprComun expr) {
        return switch (expr) {
            case Identificador id -> new LugarVariable(expresiones.variable(id));
            case AccesoArray a -> elemento(a);
            case AccesoAtributo a -> campo(a);
            default -> throw new IllegalStateException(
                    "Pig C3D: no se puede asignar a " + expr.getClass().getSimpleName());
        };
    }

    private Lugar elemento(AccesoArray a) {
        Operando arreglo = expresiones.generar(a.arreglo());
        Operando indice = expresiones.generar(a.indice());
        String tipo = arreglo.tipo();
        if (!tipo.endsWith("[]")) throw new IllegalStateException("Pig C3D: '" + arreglo.texto() + "' no es un arreglo");
        return new LugarElemento(arreglo, indice, tipo.substring(0, tipo.length() - 2));
    }

    private Lugar campo(AccesoAtributo a) {
        Operando objeto = expresiones.generar(a.objeto());
        var campo = campos.buscar(objeto.tipo(), a.atributo()).orElseThrow(() -> new IllegalStateException(
                "Pig C3D: '" + objeto.tipo() + "' no tiene el campo '" + a.atributo() + "'"));
        return new LugarCampo(objeto, a.atributo(), campo.tipo());
    }
}