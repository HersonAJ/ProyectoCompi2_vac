package com.example.stack_over_pig2.zetariano.ast.nodos;

import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras;
import com.example.stack_over_pig2.comun.sentencias.CicloMientras;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.*;

public sealed interface NodoSentenciaZ extends NodoSentenciaComun permits
        //nodos comunes
        CicloMientras,
        CicloHacerMientras,

        DeclaracionVariableZ,
        AsignacionZ,
        ExpresionComoSentenciaZ,
        CondicionalZ,
        SwitchZ,
        CasoSwitchZ,
        CasoDefaultZ,
        CicloParaZ,
        RetornoZ,
        ImprimirZ,
        LeerZ,
        RomperZ,
        ContinuarZ,
        LlamadaSuperConstructorZ {

}