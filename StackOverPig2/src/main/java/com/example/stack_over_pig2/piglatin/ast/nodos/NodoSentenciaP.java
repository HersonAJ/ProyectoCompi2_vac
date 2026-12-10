package com.example.stack_over_pig2.piglatin.ast.nodos;

import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;

public sealed interface NodoSentenciaP extends NodoASTpig permits
        DeclaracionVariableP,
        DeclaracionArregloP,
        DeclaracionStructP,
        AsignacionP,
        IncrementoDecrementoP,
        CondicionalP,
        CicloDumP,
        CicloFacereP,
        CicloPerP,
        LecturaP,
        EscrituraP,
        InterrupcionCicloP,
        LlamadaFuncionSentenciaP,
        LlamadaMetodoSentenciaP {

    TipoNodoSentenciaP tipoNodo();
}