package com.example.stack_over_pig2.zetariano.semantica.tabla_tipos;

import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;
import com.example.stack_over_pig2.comun.semantica.TablaTiposBase;

public class TablaTiposZ extends TablaTiposBase {

    public TablaTiposZ() {
        registrarPrimitivo("int", 4);
        registrarPrimitivo("double", 8);
        registrarPrimitivo("char", 1);
        registrarPrimitivo("boolean", 1);
        registrarCadena("String");
    }

    public boolean declararClase(String nombre, String padre) {
        return registrarClase(nombre, padre, TablaSimboloBase.AMBITO_GLOBAL);
    }

    public boolean declararClaseExterna(String nombre, String padre) {
        return registrarClase(nombre, padre, TablaSimboloBase.AMBITO_IMPORTADO);
    }
}
