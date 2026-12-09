package com.example.stack_over_pig2.Y.ast.nodos;

import com.example.stack_over_pig2.Y.ast.nodos.sentencias.*;

public sealed interface NodoSentencia extends NodoASTy permits
        DeclaracionVariable,
        DeclaracionArreglo,
        DeclaracionMatriz,
        DeclaracionEstructura,
        DeclaracionEstructuraLocal,
        Asignacion,
        IncrementoDecremento,
        Condicional,
        Elegir,
        CasoElegir,
        SiempreElegir,
        CicloPara,
        CicloMientras,
        CicloHacerMientras,
        Retorno,
        Imprimir,
        Leer,
        Romper,
        Continuar {

    TipoNodoSentencia tipoNodo();
}