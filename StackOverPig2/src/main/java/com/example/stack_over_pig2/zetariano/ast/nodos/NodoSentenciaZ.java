package com.example.stack_over_pig2.zetariano.ast.nodos;

import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.*;

public sealed interface NodoSentenciaZ extends NodoASTz permits
        DeclaracionVariableZ,
        AsignacionZ,
        ExpresionComoSentenciaZ,
        CondicionalZ,
        SwitchZ,
        CasoSwitchZ,
        CasoDefaultZ,
        CicloParaZ,
        CicloMientrasZ,
        CicloHacerMientrasZ,
        RetornoZ,
        ImprimirZ,
        LeerZ,
        RomperZ,
        ContinuarZ,
        LlamadaSuperConstructorZ {

    TipoNodoSentenciaZ tipoNodo();
}