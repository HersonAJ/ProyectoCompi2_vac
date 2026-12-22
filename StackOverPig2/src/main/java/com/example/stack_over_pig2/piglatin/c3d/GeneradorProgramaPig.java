package com.example.stack_over_pig2.piglatin.c3d;

import com.example.stack_over_pig2.comun.c3d.fabricas.FabricaEtiquetas;
import com.example.stack_over_pig2.comun.c3d.generador.CatalogoClases;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradoresComunes;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoProgramaP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.List;

/** El main de Pig: primero las variables globales y después el cuerpo del MAIOR. */
public class GeneradorProgramaPig {

    public FuncionC3D generarMain(NodoProgramaP programa, FabricaEtiquetas etiquetas,
                                  TablaSimbolosPig tabla, CatalogoClases clases) {
        CuerpoFuncion cuerpo = new CuerpoFuncion(etiquetas);
        GeneradoresComunes g = new GeneradoresComunes(cuerpo, new CatalogoFuncionesPig(tabla), clases,
                new ResolvedorCamposPig(tabla), new ExpresionesPropiasPig());
        GeneradorSentenciasPig sentencias = new GeneradorSentenciasPig(cuerpo, g);

        sentencias.generarBloque(programa.variablesGlobales());
        sentencias.generarBloque(programa.cuerpoMain());
        return new FuncionC3D("main", List.of(), TiposCanonicos.VACIO, cuerpo.cuartetas());
    }
}