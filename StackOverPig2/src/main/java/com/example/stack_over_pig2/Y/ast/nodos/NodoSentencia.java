package com.example.stack_over_pig2.Y.ast.nodos;

import com.example.stack_over_pig2.Y.ast.nodos.sentencias.Continuar;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;

public sealed interface NodoSentencia extends NodoSentenciaComun permits
        // comunes
        com.example.stack_over_pig2.comun.sentencias.CicloMientras,
        com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras,
        // específicos de .y
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.DeclaracionVariable,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.DeclaracionArreglo,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.DeclaracionMatriz,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.DeclaracionEstructura,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.DeclaracionEstructuraLocal,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.Asignacion,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.IncrementoDecremento,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.Condicional,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.Elegir,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.CasoElegir,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.SiempreElegir,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.CicloPara,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.Retorno,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.Imprimir,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.Leer,
        com.example.stack_over_pig2.Y.ast.nodos.sentencias.Romper,
        Continuar {
}