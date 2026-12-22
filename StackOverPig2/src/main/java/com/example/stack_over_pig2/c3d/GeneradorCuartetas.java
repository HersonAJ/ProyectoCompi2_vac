package com.example.stack_over_pig2.c3d;

import com.example.stack_over_pig2.Y.ast.nodos.NodoProgramaY;
import com.example.stack_over_pig2.Y.c3d.GeneradorProgramaY;
import com.example.stack_over_pig2.comun.c3d.fabricas.FabricaEtiquetas;
import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoProgramaP;
import com.example.stack_over_pig2.piglatin.c3d.ExtractorEstructurasPig;
import com.example.stack_over_pig2.piglatin.c3d.GeneradorProgramaPig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoClaseZ;
import com.example.stack_over_pig2.zetariano.c3d.CatalogoClasesZ;
import com.example.stack_over_pig2.zetariano.c3d.ExtractorClasesZ;
import com.example.stack_over_pig2.zetariano.c3d.GeneradorClaseZ;

import java.util.ArrayList;
import java.util.List;

// Punto de entrada del codigo intermedio. Se llama solo si el analisis semantico no dio errores.
public class GeneradorCuartetas {

    public ProgramaC3D generar(NodoProgramaP programa, TablaSimbolosPig tabla) {
        return generar(programa, tabla, List.of(), List.of());
    }

    public ProgramaC3D generar(NodoProgramaP programa, TablaSimbolosPig tabla, List<NodoProgramaY.Programa> programasY) {
        return generar(programa, tabla, programasY, List.of());
    }

    // 'programasY' y 'clasesZ' son lo que el .pig importo (las clases incluyen las superclases que se cargaron).
    public ProgramaC3D generar(NodoProgramaP programa, TablaSimbolosPig tabla,
                               List<NodoProgramaY.Programa> programasY, List<NodoClaseZ> clasesZ) {
        // Una sola fabrica de etiquetas
        FabricaEtiquetas etiquetas = new FabricaEtiquetas();
        CatalogoClasesZ catalogo = new CatalogoClasesZ(clasesZ);
        List<FuncionC3D> funciones = new ArrayList<>();
        // Primero se genera el main de Pig
        funciones.add(new GeneradorProgramaPig().generarMain(programa, etiquetas, tabla, catalogo));
        List<EstructuraC3D> estructuras = new ArrayList<>(ExtractorEstructurasPig.desde(tabla));

        GeneradorProgramaY generadorY = new GeneradorProgramaY();
        for (NodoProgramaY.Programa y : programasY) {
            funciones.addAll(generadorY.generarFunciones(y, etiquetas, estructuras));
        }

        List<ClaseC3D> clases = new ArrayList<>();
        GeneradorClaseZ generadorZ = new GeneradorClaseZ(catalogo, etiquetas);
        for (NodoClaseZ c : clasesZ) {
            funciones.addAll(generadorZ.generar(c));
            clases.add(ExtractorClasesZ.convertir(c));
        }

        return new ProgramaC3D(funciones, clases, estructuras);
    }
}