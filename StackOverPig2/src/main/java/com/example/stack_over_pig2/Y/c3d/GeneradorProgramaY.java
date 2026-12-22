package com.example.stack_over_pig2.Y.c3d;

import com.example.stack_over_pig2.Y.ast.nodos.NodoFuncion;
import com.example.stack_over_pig2.Y.ast.nodos.NodoParametro;
import com.example.stack_over_pig2.Y.ast.nodos.NodoProgramaY;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.fabricas.FabricaEtiquetas;
import com.example.stack_over_pig2.comun.c3d.generador.CatalogoClases;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.FirmaFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradoresComunes;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ParametroC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.ArrayList;
import java.util.List;

/** Una FuncionC3D por cada función del archivo .y. */
public class GeneradorProgramaY {

    /** Las estructuras declaradas dentro de una función se agregan a 'estructurasLocales'. */
    public List<FuncionC3D> generarFunciones(NodoProgramaY.Programa programa, FabricaEtiquetas etiquetas,
                                             List<EstructuraC3D> estructurasLocales) {
        CatalogoFuncionesY catalogo = new CatalogoFuncionesY(programa);
        List<FuncionC3D> resultado = new ArrayList<>();
        for (NodoFuncion f : programa.funciones()) {
            resultado.add(funcion((NodoFuncion.Funcion) f, programa, catalogo, etiquetas, estructurasLocales));
        }
        return resultado;
    }

    private FuncionC3D funcion(NodoFuncion.Funcion fn, NodoProgramaY.Programa programa, CatalogoFuncionesY catalogo,
                               FabricaEtiquetas etiquetas, List<EstructuraC3D> estructurasLocales) {
        FirmaFuncion firma = catalogo.buscar(fn.nombre()).orElseThrow();
        CuerpoFuncion cuerpo = new CuerpoFuncion(etiquetas);
        cuerpo.tipoRetorno(firma.tipoRetorno());

        ResolvedorCamposY campos = new ResolvedorCamposY(programa);   // uno por función: las locales no se filtran a otras
        GeneradoresComunes g = new GeneradoresComunes(cuerpo, catalogo, CatalogoClases.VACIO, campos, new ExpresionesPropiasY());
        GeneradorSentenciasY sentencias = new GeneradorSentenciasY(cuerpo, g, campos, estructurasLocales);

        List<ParametroC3D> parametros = new ArrayList<>();
        for (int i = 0; i < fn.parametros().size(); i++) {
            NodoParametro.Parametro p = (NodoParametro.Parametro) fn.parametros().get(i);
            String tipo = firma.tiposParametros().get(i);
            Variable v = cuerpo.nombres().declarar(p.nombre(), tipo);
            parametros.add(new ParametroC3D(v.nombre(), tipo));
        }

        sentencias.generarBloque(fn.cuerpo());
        if (TiposCanonicos.VACIO.equals(firma.tipoRetorno())) cuerpo.emitir(new RetornoFuncion(null));   // return final implícito
        return new FuncionC3D(firma.nombre(), parametros, firma.tipoRetorno(), cuerpo.cuartetas());
    }
}