package com.example.y.ast.nodos;

public sealed interface NodoSentencia extends NodoASTy permits
        com.example.y.ast.nodos.sentencias.DeclaracionVariable,
        com.example.y.ast.nodos.sentencias.DeclaracionArreglo,
        com.example.y.ast.nodos.sentencias.DeclaracionMatriz,
        com.example.y.ast.nodos.sentencias.DeclaracionEstructura,
        com.example.y.ast.nodos.sentencias.DeclaracionEstructuraLocal,
        com.example.y.ast.nodos.sentencias.Asignacion,
        com.example.y.ast.nodos.sentencias.IncrementoDecremento,
        com.example.y.ast.nodos.sentencias.Condicional,
        com.example.y.ast.nodos.sentencias.Elegir,
        com.example.y.ast.nodos.sentencias.CasoElegir,
        com.example.y.ast.nodos.sentencias.SiempreElegir,
        com.example.y.ast.nodos.sentencias.CicloPara,
        com.example.y.ast.nodos.sentencias.CicloMientras,
        com.example.y.ast.nodos.sentencias.CicloHacerMientras,
        com.example.y.ast.nodos.sentencias.Retorno,
        com.example.y.ast.nodos.sentencias.Imprimir,
        com.example.y.ast.nodos.sentencias.Leer,
        com.example.y.ast.nodos.sentencias.Romper,
        com.example.y.ast.nodos.sentencias.Continuar {

    TipoNodoSentencia tipoNodo();
}