package com.example.stack_over_pig2.Y.semantica.tabla_tipos;

import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;
import com.example.stack_over_pig2.comun.semantica.TablaTiposBase;

public class TablaTiposY extends TablaTiposBase {

    public TablaTiposY() {
        registrarPrimitivo("entero", 4);
        registrarPrimitivo("flotante", 8);
        registrarPrimitivo("caracter", 1);
        registrarPrimitivo("bool", 1);
        registrarCadena("cadena");
    }

    /** Estructura global, o local a una función: en ese caso pasa AMBITO "función X". */
    public boolean declararEstructura(String nombre, String ambito) {
        return registrarEstructura(nombre, ambito);
    }

    public boolean declararEstructura(String nombre) {
        return declararEstructura(nombre, TablaSimboloBase.AMBITO_GLOBAL);
    }
}