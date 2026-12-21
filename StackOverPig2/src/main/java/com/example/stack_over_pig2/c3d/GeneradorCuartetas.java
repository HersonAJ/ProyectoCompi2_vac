package com.example.stack_over_pig2.c3d;

import com.example.stack_over_pig2.comun.c3d.fabricas.FabricaEtiquetas;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoProgramaP;
import com.example.stack_over_pig2.piglatin.c3d.ExtractorEstructurasPig;
import com.example.stack_over_pig2.piglatin.c3d.GeneradorProgramaPig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.List;

/** Punto de entrada del código intermedio. Lo llaman la UI y, después, los emisores de C y RISC-V. */
public class GeneradorCuartetas {

    /** Se llama solo si el análisis semántico no dio errores. */
    public ProgramaC3D generar(NodoProgramaP programa, TablaSimbolosPig tabla) {
        FabricaEtiquetas etiquetas = new FabricaEtiquetas();
        FuncionC3D main = new GeneradorProgramaPig().generarMain(programa, etiquetas, tabla);
        return new ProgramaC3D(List.of(main), List.of(), ExtractorEstructurasPig.desde(tabla));
    }
}