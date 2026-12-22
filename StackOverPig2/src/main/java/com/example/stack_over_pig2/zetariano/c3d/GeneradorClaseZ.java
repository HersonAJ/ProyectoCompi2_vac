package com.example.stack_over_pig2.zetariano.c3d;

import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.fabricas.FabricaEtiquetas;
import com.example.stack_over_pig2.comun.c3d.generador.CuerpoFuncion;
import com.example.stack_over_pig2.comun.c3d.generador.GeneradoresComunes;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ParametroC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoClaseZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoConstructor;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoMetodo;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoParametroZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.LlamadaSuperConstructorZ;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Las funciones de una clase de Z: cada constructor y cada metodo recibe 'this' como primer parámetro. */
public class GeneradorClaseZ {

    private final CatalogoClasesZ catalogo;
    private final FabricaEtiquetas etiquetas;

    public GeneradorClaseZ(CatalogoClasesZ catalogo, FabricaEtiquetas etiquetas) {
        this.catalogo = catalogo;
        this.etiquetas = etiquetas;
    }

    public List<FuncionC3D> generar(NodoClaseZ clase) {
        List<FuncionC3D> funciones = new ArrayList<>();
        if (clase.constructores().isEmpty()) {
            String nombre = CatalogoClasesZ.nombreConstructor(clase.nombre(), List.of());
            funciones.add(construir(clase, nombre, List.of(), TiposCanonicos.VACIO, List.of(), true));
        }
        for (NodoConstructor c : clase.constructores()) {
            String nombre = CatalogoClasesZ.nombreConstructor(clase.nombre(), CatalogoClasesZ.tiposDe(c.parametros()));
            funciones.add(construir(clase, nombre, c.parametros(), TiposCanonicos.VACIO, c.cuerpo(), true));
        }
        for (NodoMetodo m : clase.metodos()) {
            String nombre = CatalogoClasesZ.nombreMetodo(clase.nombre(), m.nombre(), CatalogoClasesZ.tiposDe(m.parametros()));
            funciones.add(construir(clase, nombre, m.parametros(), TiposCanonicos.canonico(m.tipoRetorno()), m.cuerpo(), false));
        }
        return funciones;
    }

    private FuncionC3D construir(NodoClaseZ clase, String nombreFuncion, List<NodoParametroZ> parametrosFuente,
                                 String tipoRetorno, List<NodoSentenciaComun> cuerpoFuente, boolean esConstructor) {
        CuerpoFuncion cuerpo = new CuerpoFuncion(etiquetas);
        cuerpo.claseActual(clase.nombre());
        cuerpo.tipoRetorno(tipoRetorno);
        GeneradoresComunes g = new GeneradoresComunes(cuerpo, n -> Optional.empty(), catalogo,
                new ResolvedorCamposZ(catalogo), new ExpresionesPropiasZ());
        GeneradorSentenciasZ sentencias = new GeneradorSentenciasZ(cuerpo, g);

        List<ParametroC3D> parametros = new ArrayList<>();
        Variable esto = cuerpo.nombres().declarar("this", clase.nombre());
        parametros.add(new ParametroC3D("this", clase.nombre()));
        for (NodoParametroZ p : parametrosFuente) {
            String tipo = TiposCanonicos.canonico(p.tipo());
            Variable v = cuerpo.nombres().declarar(p.nombre(), tipo);
            parametros.add(new ParametroC3D(v.nombre(), tipo));
        }

        // sin super(...) explícito, un constructor llama al del padre sin argumentos
        if (esConstructor && clase.superClase() != null && !empiezaConSuper(cuerpoFuente)) {
            g.llamadas().constructor(esto, clase.superClase(), List.of());
        }
        sentencias.generarBloque(cuerpoFuente);
        if (TiposCanonicos.VACIO.equals(tipoRetorno)) cuerpo.emitir(new RetornoFuncion(null));
        return new FuncionC3D(nombreFuncion, parametros, tipoRetorno, cuerpo.cuartetas());
    }

    private boolean empiezaConSuper(List<NodoSentenciaComun> cuerpo) {
        return !cuerpo.isEmpty() && cuerpo.get(0) instanceof LlamadaSuperConstructorZ;
    }
}