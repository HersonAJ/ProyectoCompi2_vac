package com.example.stack_over_pig2.comun;

public enum TipoNodoExpr {

    // Comunes
    LITERAL_ENTERO,
    LITERAL_DECIMAL,
    LITERAL_FLOTANTE,      // alias de .y para decimal
    LITERAL_CADENA,
    LITERAL_TEXTO,         // alias de PigLatin
    LITERAL_CARACTER,
    LITERAL_BOOL,
    LITERAL_NULO,
    LISTA_LITERAL,
    IDENTIFICADOR,
    ACCESO_ARRAY,
    ACCESO_ATRIBUTO,
    BINARIA,
    UNARIA,
    INCREMENTO_DECREMENTO,
    LLAMADA_FUNCION,
    LLAMADA_METODO,
    LLAMADA_METODO_SUPER,
    INSTANCIA_OBJETO,
    ARREGLO_NUEVO,
    OBJETO_ACTUAL,
    TERNARIA,
    LEER
}
