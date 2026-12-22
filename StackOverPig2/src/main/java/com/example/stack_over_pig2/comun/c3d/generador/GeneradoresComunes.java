package com.example.stack_over_pig2.comun.c3d.generador;

/** Crea y conecta los generadores compartidos de una función. Cada lenguaje aporta su catálogo, sus campos y sus expresiones propias. */
public class GeneradoresComunes {

    private final GeneradorExpresiones expresiones;
    private final GeneradorCondiciones condiciones;
    private final ResolvedorLugares lugares;
    private final GeneradorLlamadasMetodo llamadas;
    private final GeneradorDeclaraciones declaraciones;
    private final GeneradorAsignaciones asignaciones;
    private final GeneradorControl control;
    private final GeneradorSwitch seleccion;

    public GeneradoresComunes(CuerpoFuncion cuerpo, CatalogoFunciones funciones, CatalogoClases clases,
                              ResolvedorCampos campos, ExpresionesPropias propias) {
        expresiones = new GeneradorExpresiones(cuerpo, funciones, propias);
        condiciones = new GeneradorCondiciones(cuerpo, expresiones);
        lugares = new ResolvedorLugares(cuerpo, expresiones, campos);
        llamadas = new GeneradorLlamadasMetodo(cuerpo, clases);
        llamadas.conectar(expresiones);
        expresiones.conectar(condiciones, lugares, llamadas);
        declaraciones = new GeneradorDeclaraciones(cuerpo, expresiones, campos);
        asignaciones = new GeneradorAsignaciones(cuerpo, expresiones, lugares, campos);
        control = new GeneradorControl(cuerpo, condiciones);
        seleccion = new GeneradorSwitch(cuerpo, expresiones);
    }

    /** El generador de sentencias de cada lenguaje se registra aquí para que control y switch generen sus cuerpos. */
    public void conectar(GeneradorBloque bloques) {
        control.conectar(bloques);
        seleccion.conectar(bloques);
    }

    public GeneradorExpresiones expresiones() { return expresiones; }
    public ResolvedorLugares lugares() { return lugares; }
    public GeneradorLlamadasMetodo llamadas() { return llamadas; }
    public GeneradorDeclaraciones declaraciones() { return declaraciones; }
    public GeneradorAsignaciones asignaciones() { return asignaciones; }
    public GeneradorControl control() { return control; }
    public GeneradorSwitch seleccion() { return seleccion; }
}