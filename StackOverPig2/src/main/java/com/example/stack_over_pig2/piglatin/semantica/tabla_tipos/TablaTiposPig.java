package com.example.stack_over_pig2.piglatin.semantica.tabla_tipos;

import com.example.stack_over_pig2.comun.semantica.TablaSimboloBase;
import com.example.stack_over_pig2.comun.semantica.TablaTiposBase;

public class TablaTiposPig extends TablaTiposBase {

    public TablaTiposPig() {
        registrarPrimitivo("numerus", 4);
        registrarPrimitivo("decimalis", 8);
        registrarPrimitivo("littera", 1);
        registrarPrimitivo("bool", 1);
        registrarCadena("textum");
    }

    // En Pig tod lo que no es primitivo viene de un import (.y o .z)
    public boolean declararEstructuraImportada(String nombre) {
        return registrarEstructura(nombre, TablaSimboloBase.AMBITO_IMPORTADO);
    }

    public boolean declararClaseImportada(String nombre, String padre) {
        return registrarClase(nombre, padre, TablaSimboloBase.AMBITO_IMPORTADO);
    }
}