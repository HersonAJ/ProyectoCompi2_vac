package com.example.stack_over_pig2.piglatin.ast.nodos;

import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras;
import com.example.stack_over_pig2.comun.sentencias.CicloMientras;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;

public sealed interface NodoSentenciaP extends NodoSentenciaComun permits
        //nodos comumes
        CicloHacerMientras,
        CicloMientras,
        //nodos especiales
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
}