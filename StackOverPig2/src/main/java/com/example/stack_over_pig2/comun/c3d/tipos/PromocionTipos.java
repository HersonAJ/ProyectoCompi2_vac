package com.example.stack_over_pig2.comun.c3d.tipos;

public final class PromocionTipos {

    private PromocionTipos() { }

    public static String resultado(String izquierda, String derecha) {
        if (TiposCanonicos.DECIMAL.equals(izquierda) || TiposCanonicos.DECIMAL.equals(derecha)) {
            return TiposCanonicos.DECIMAL;
        }
        return TiposCanonicos.ENTERO;
    }
}