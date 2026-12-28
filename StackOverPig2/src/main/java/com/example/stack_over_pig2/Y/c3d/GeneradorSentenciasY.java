package com.example.stack_over_pig2.Y.c3d;

import com.example.stack_over_pig2.Y.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.ImprimirConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.es.LeerConsola;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.cuartetas.operaciones.OperacionBinaria;
import com.example.stack_over_pig2.comun.c3d.cuartetas.valores.AsignacionVariable;
import com.example.stack_over_pig2.comun.c3d.generador.*;
import com.example.stack_over_pig2.comun.c3d.operandos.Literal;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.operandos.Variable;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;
import com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras;
import com.example.stack_over_pig2.comun.sentencias.CicloMientras;
import com.example.stack_over_pig2.piglatin.c3d.lugares.Lugar;
import com.example.stack_over_pig2.piglatin.c3d.lugares.LugarVariable;

import java.util.List;

/** Recorre las sentencias de Y y reparte cada una a los generadores comunes. */
public class GeneradorSentenciasY implements GeneradorBloque {

    private final CuerpoFuncion cuerpo;
    private final GeneradoresComunes g;
    private final ResolvedorCamposY campos;
    private final List<EstructuraC3D> estructurasLocales;

    public GeneradorSentenciasY(CuerpoFuncion cuerpo, GeneradoresComunes g, ResolvedorCamposY campos,
                                List<EstructuraC3D> estructurasLocales) {
        this.cuerpo = cuerpo;
        this.g = g;
        this.campos = campos;
        this.estructurasLocales = estructurasLocales;
        g.conectar(this);
    }

    @Override
    public void generarBloque(List<NodoSentenciaComun> sentencias) {
        for (NodoSentenciaComun s : sentencias) generarSentencia(s);
    }

    @Override
    public void generarSentencia(NodoSentenciaComun s) {
        switch (s) {
            case DeclaracionVariable d -> declaracionVariable(d);
            case DeclaracionArreglo d -> g.declaraciones().arreglo(d.tipo(), d.nombre(), d.tamano(), d.inicializacion());
            case DeclaracionMatriz d -> g.declaraciones().matriz(d.tipo(), d.nombre(), d.filas(), d.columnas(), d.inicializacion());
            case DeclaracionEstructura d -> g.declaraciones().estructura(d.tipoEstructura(), d.nombre(), d.inicializacion());
            case DeclaracionEstructuraLocal d -> estructuraLocal(d);
            case Asignacion a -> asignacion(a);
            case IncrementoDecremento i -> g.expresiones().incremento(i.destino(), i.operador(), true);
            case Condicional c -> g.control().condicional(c.condicion(), c.cuerpoSi(),
                    c.ramasSino().stream().map(r -> new GeneradorControl.Rama(r.condicion(), r.cuerpo())).toList(),
                    c.cuerpoContrario());
            case Elegir e -> elegir(e);
            case CicloPara c -> g.control().para(() -> inicioPara(c), c.condicion(), () -> actualizacionPara(c), c.cuerpo());
            case CicloMientras c -> g.control().mientras(c.condicion(), c.cuerpo());
            case CicloHacerMientras c -> g.control().hacerMientras(c.cuerpo(), c.condicion());
            case Retorno r -> retorno(r);
            case Imprimir i -> cuerpo.emitir(new ImprimirConsola(g.expresiones().generar(i.expresion()), true));
            case Romper r -> g.control().romper();
            case Continuar c -> g.control().continuar();
            // leer() sin destino: consume la linea y descarta el valor.
            case Leer l -> cuerpo.emitir(new LeerConsola(cuerpo.nuevoTemporal(TiposCanonicos.TEXTO)));
            default -> throw new UnsupportedOperationException(
                    "Y C3D: sentencia aún no soportada: " + s.getClass().getSimpleName());
        }
    }

    private void declaracionVariable(DeclaracionVariable d) {
        if (d.inicializacion() instanceof com.example.stack_over_pig2.Y.ast.nodos.expr.Leer) {
            Variable v = cuerpo.nombres().declarar(d.nombre(), TiposCanonicos.canonico(d.tipo()));
            cuerpo.emitir(new LeerConsola(v));
            return;
        }
        g.declaraciones().variable(d.tipo(), d.nombre(), d.inicializacion());
    }

    private void asignacion(Asignacion a) {
        if (a.valor() instanceof com.example.stack_over_pig2.Y.ast.nodos.expr.Leer) {
            Lugar destino = g.lugares().resolver(a.destino());
            if (destino instanceof LugarVariable lv) {
                cuerpo.emitir(new LeerConsola(lv.variable()));
            } else {
                var leido = cuerpo.nuevoTemporal(destino.tipo());
                cuerpo.emitir(new LeerConsola(leido));
                destino.guardar(cuerpo, leido);
            }
            return;
        }
        g.asignaciones().asignar(a.destino(), a.valor());
    }

    /** Se registra en el catálogo para poder usarla desde esta función; el programa la lleva en su lista de estructuras. */
    private void estructuraLocal(DeclaracionEstructuraLocal d) {
        EstructuraC3D e = campos.registrar(d.estructura());
        if (estructurasLocales.stream().noneMatch(x -> x.nombre().equals(e.nombre()))) estructurasLocales.add(e);
    }

    private void elegir(Elegir e) {
        List<GeneradorSwitch.Caso> casos = e.casos().stream()
                .map(c -> new GeneradorSwitch.Caso(c.valor(), c.cuerpo())).toList();
        g.seleccion().generar(e.expresion(), casos, e.siempre() == null ? null : e.siempre().cuerpo());
    }

    private void inicioPara(CicloPara c) {
        String tipo = TiposCanonicos.canonico(c.tipoInicializacion());
        Operando valor = g.expresiones().generar(c.valorInicial());
        Variable v = cuerpo.nombres().declarar(c.nombreVariable(), tipo);
        cuerpo.emitir(new AsignacionVariable(v, ConversorTipos.a(cuerpo, valor, tipo)));
    }

    private void actualizacionPara(CicloPara c) {
        Variable v = g.expresiones().variable(c.nombreVariable());
        String op = "++".equals(c.operadorActualizacion()) ? "+" : "-";
        cuerpo.emitir(new OperacionBinaria(v, v, op, new Literal(1, TiposCanonicos.ENTERO)));
    }

    private void retorno(Retorno r) {
        Operando valor = r.valor() == null ? null
                : ConversorTipos.a(cuerpo, g.expresiones().generar(r.valor()), cuerpo.tipoRetorno());
        cuerpo.emitir(new RetornoFuncion(valor));
    }
}