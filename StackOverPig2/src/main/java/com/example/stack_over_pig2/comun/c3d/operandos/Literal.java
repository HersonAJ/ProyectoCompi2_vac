package com.example.stack_over_pig2.comun.c3d.operandos;

public record Literal(Object valor, String tipo) implements Operando{

    @Override
    public String texto() {
        return switch (tipo) {
            case "texto" -> "\"" + valor + "\"";
            case "caracter" -> "'" + valor + "'";
            case "nulo" -> "null";
            default -> String.valueOf(valor);
        };
    }
}
