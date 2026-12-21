package com.example.stack_over_pig2.comun.c3d.tipos;

/** Una sola tabla de nombres de tipo para los tres lenguajes */
public final class TiposCanonicos {

    public static final String ENTERO = "entero";
    public static final String DECIMAL = "decimal";
    public static final String CARACTER = "caracter";
    public static final String BOOLEANO = "booleano";
    public static final String TEXTO = "texto";
    public static final String VACIO = "void";
    public static final String NULO = "nulo";

    private TiposCanonicos() { }

    /** Nombre del tipo en Y, Z o Pig a su nombre canónico. Una clase o estructura conserva su nombre. */
    public static String canonico(String tipoFuente) {
        if (tipoFuente == null) return VACIO;
        if (tipoFuente.endsWith("[]")) return canonico(tipoFuente.substring(0, tipoFuente.length() - 2)) + "[]";
        return switch (tipoFuente) {
            case "entero", "int", "numerus" -> ENTERO;
            case "flotante", "double", "decimalis" -> DECIMAL;
            case "caracter", "char", "littera" -> CARACTER;
            case "bool", "boolean" -> BOOLEANO;
            case "cadena", "String", "textum" -> TEXTO;
            default -> tipoFuente;
        };
    }

    public static boolean esNumerico(String t) { return ENTERO.equals(t) || DECIMAL.equals(t); }
}