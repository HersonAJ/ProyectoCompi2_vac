package com.example.stack_over_pig2.zetariano.semantica.validadores.tipos;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.expr.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.RetornoZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.Firma;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.Parametro;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.TablaSimbolosZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.acceso.ControlAccesoZ;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Categoria: TIPOS (inferencia y compatibilidad en .z).
 * indices y rangos, acceso a atributos y metodos, operadores, ternario, sobrecarga,
 * inicializacion, asignacion (=, +=, -=, *=), condiciones, retorno y tipo del switch.
 * Un objeto de una clase hija se acepta donde se espera uno de su clase padre.
 */
public class ValidadorTiposZ {

    public record TipoResuelto(String base, int dimensiones) {
        public boolean esArreglo() { return dimensiones > 0; }
    }

    private static final String INT = "int";
    private static final String DOUBLE = "double";
    private static final String CHAR = "char";
    private static final String BOOLEAN = "boolean";
    private static final String STRING = "String";
    private static final String NULO = "null";

    private final TablaSimbolosZ tabla;
    private final List<ErrorSemantico> errores;
    private final ControlAccesoZ control;

    public ValidadorTiposZ(TablaSimbolosZ tabla, List<ErrorSemantico> errores, ControlAccesoZ control) {
        this.tabla = tabla;
        this.errores = errores;
        this.control = control;
    }

    private boolean esPrimitivo(String t) { return INT.equals(t) || DOUBLE.equals(t) || CHAR.equals(t) || BOOLEAN.equals(t); }
    private boolean esNumerico(String t) { return INT.equals(t) || DOUBLE.equals(t); }

    // INFERENCIA
    public TipoResuelto tipoDeExpresion(NodoExprComun expr) {
        if (expr == null) return null;

        return switch (expr) {
            case LiteralEntero e -> new TipoResuelto(INT, 0);
            case LiteralDecimal e -> new TipoResuelto(DOUBLE, 0);
            case LiteralCadena e -> new TipoResuelto(STRING, 0);
            case LiteralCaracter e -> new TipoResuelto(CHAR, 0);
            case LiteralBool e -> new TipoResuelto(BOOLEAN, 0);
            case LiteralNuloZ e -> new TipoResuelto(NULO, 0);
            case ObjetoActualZ e -> new TipoResuelto(tabla.getNombreClase(), 0);
            case ListaLiteralZ e -> null;
            case Identificador id -> tabla.buscarVariable(id.nombre())
                    .map(s -> new TipoResuelto(s.tipo(), s.dimensiones())).orElse(null);
            case AccesoArray a -> tipoDeAccesoArray(a);
            case AccesoAtributo a -> tipoDeAccesoAtributo(a);
            case Binaria b -> tipoResultanteBinaria(b.operador(), tipoDeExpresion(b.izquierda()),
                    tipoDeExpresion(b.derecha()), b.derecha(), b.linea(), b.columna());
            case UnariaZ u -> tipoDeUnaria(u);
            case IncrementoDecremento i -> tipoDeIncremento(i);
            case TernariaZ t -> tipoDeTernaria(t);
            case LlamadaFuncion l -> tipoDeLlamadaFuncion(l);
            case LlamadaMetodo l -> tipoDeLlamadaMetodo(l);
            case InstanciaObjetoZ i -> tipoDeInstancia(i);
            case ArregloNuevoZ a -> tipoDeArregloNuevo(a);
            case LlamadaMetodoSuperZ l -> tipoDeLlamadaSuper(l);
            default -> null;
        };
    }

    private TipoResuelto tipoDeAccesoArray(AccesoArray acceso) {
        TipoResuelto tipoIndice = tipoDeExpresion(acceso.indice());
        if (tipoIndice != null && !INT.equals(tipoIndice.base())) {
            errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(), "Tipo incompatible",
                    "El indice de un arreglo debe ser 'int', se encontro '" + tipoIndice.base() + "'"));
        }
        TipoResuelto tipoArreglo = tipoDeExpresion(acceso.arreglo());
        if (tipoArreglo == null) return null;
        if (tipoArreglo.dimensiones() == 0) {
            errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(), "Tipo incompatible",
                    "No se puede indexar un valor que no es arreglo"));
            return null;
        }
        if (acceso.arreglo() instanceof Identificador id && acceso.indice() instanceof LiteralEntero lit) {
            Optional<?> ignorado = Optional.empty();
            tabla.buscarVariable(id.nombre()).ifPresent(s -> {
                if (s.tamanoConocido() != null) {
                    int tamano = s.tamanoConocido();
                    if (lit.valor() < 0 || lit.valor() >= tamano) {
                        errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(), "Indice fuera de rango",
                                "El indice " + lit.valor() + " esta fuera del rango valido [0, "
                                        + (tamano - 1) + "] para '" + id.nombre() + "'"));
                    }
                }
            });
        }
        return new TipoResuelto(tipoArreglo.base(), tipoArreglo.dimensiones() - 1);
    }

    private TipoResuelto tipoDeAccesoAtributo(AccesoAtributo acceso) {
        TipoResuelto tipoObjeto = tipoDeExpresion(acceso.objeto());
        if (tipoObjeto == null) return null;

        if (!tabla.esClaseConocida(tipoObjeto.base())) {
            errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(), "Acceso invalido",
                    "No se puede acceder a '" + acceso.atributo() + "' porque '" + tipoObjeto.base() + "' no es un objeto"));
            return null;
        }
        var atributo = tabla.buscarAtributoEn(tipoObjeto.base(), acceso.atributo());
        if (atributo.isEmpty()) {
            errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(), "Atributo no declarado",
                    "'" + acceso.atributo() + "' no existe en la clase '" + tipoObjeto.base() + "'"));
            return null;
        }
        control.verificar(atributo.get().visibilidad(), atributo.get().claseDeclarante(),
                acceso.atributo(), "El atributo", acceso.linea(), acceso.columna());
        return new TipoResuelto(atributo.get().tipo(), atributo.get().dimensiones());
    }

    private TipoResuelto tipoDeUnaria(UnariaZ un) {
        TipoResuelto operando = tipoDeExpresion(un.operando());
        if (operando == null) return null;

        if ("!".equals(un.operador())) {
            if (!BOOLEAN.equals(operando.base())) {
                errores.add(new ErrorSemantico(un.linea(), un.columna(), "Tipo incompatible",
                        "'!' requiere 'boolean', se encontro '" + operando.base() + "'"));
                return null;
            }
            return operando;
        }
        if (!esNumerico(operando.base())) {
            errores.add(new ErrorSemantico(un.linea(), un.columna(), "Tipo incompatible",
                    "'-' unario requiere tipo numerico, se encontro '" + operando.base() + "'"));
            return null;
        }
        return operando;
    }

    private TipoResuelto tipoDeIncremento(IncrementoDecremento inc) {
        if (!esLValue(inc.operando())) {
            errores.add(new ErrorSemantico(inc.linea(), inc.columna(), "Operando invalido",
                    "El operador '" + inc.operador() + "' solo se puede aplicar sobre una variable, "
                            + "un elemento de arreglo o un atributo"));
            return null;
        }
        TipoResuelto operando = tipoDeExpresion(inc.operando());
        if (operando != null && !esNumerico(operando.base())) {
            errores.add(new ErrorSemantico(inc.linea(), inc.columna(), "Tipo incompatible",
                    "'" + inc.operador() + "' requiere tipo numerico"));
            return null;
        }
        return operando;
    }

    private TipoResuelto tipoDeTernaria(TernariaZ t) {
        TipoResuelto cond = tipoDeExpresion(t.condicion());
        if (cond != null && !BOOLEAN.equals(cond.base())) {
            errores.add(new ErrorSemantico(t.linea(), t.columna(), "Tipo incompatible",
                    "La condicion del ternario debe ser 'boolean'"));
        }
        TipoResuelto siVerdadero = tipoDeExpresion(t.siVerdadero());
        TipoResuelto siFalso = tipoDeExpresion(t.siFalso());
        if (siVerdadero == null || siFalso == null) return null;

        if (esAsignable(siVerdadero, siFalso)) return siVerdadero;
        if (esAsignable(siFalso, siVerdadero)) return siFalso;
        String comun = ancestroComun(siVerdadero, siFalso);
        if (comun != null) return new TipoResuelto(comun, 0);
        errores.add(new ErrorSemantico(t.linea(), t.columna(), "Tipo incompatible",
                "Las dos ramas del ternario tienen tipos incompatibles: '"
                        + siVerdadero.base() + "' y '" + siFalso.base() + "'"));
        return null;
    }

    private TipoResuelto tipoDeLlamadaFuncion(LlamadaFuncion llamada) {
        List<TipoResuelto> tiposArgs = llamada.argumentos().stream().map(this::tipoDeExpresion).toList();
        Firma firma = resolverSobrecarga(tabla.getMetodosDe(tabla.getNombreClase(), llamada.nombre()), tiposArgs,
                llamada.linea(), llamada.columna(), llamada.nombre(), "Metodo");
        if (firma != null) {
            control.verificar(firma.visibilidad(), firma.claseDeclarante(),
                    llamada.nombre(), "El metodo", llamada.linea(), llamada.columna());
        }
        return firma == null || firma.tipoRetorno() == null ? null : new TipoResuelto(firma.tipoRetorno(), 0);
    }

    private TipoResuelto tipoDeLlamadaMetodo(LlamadaMetodo llamada) {
        TipoResuelto tipoObjeto = tipoDeExpresion(llamada.objeto());
        List<TipoResuelto> tiposArgs = llamada.argumentos().stream().map(this::tipoDeExpresion).toList();
        if (tipoObjeto == null) return null;

        if (!tabla.esClaseConocida(tipoObjeto.base())) {
            errores.add(new ErrorSemantico(llamada.linea(), llamada.columna(), "Acceso invalido",
                    "No se puede llamar a '" + llamada.nombre() + "' porque '" + tipoObjeto.base() + "' no es un objeto"));
            return null;
        }
        Firma firma = resolverSobrecarga(tabla.getMetodosDe(tipoObjeto.base(), llamada.nombre()),
                tiposArgs, llamada.linea(), llamada.columna(), llamada.nombre(), "Metodo");
        if (firma != null) {
            control.verificar(firma.visibilidad(), firma.claseDeclarante(),
                    llamada.nombre(), "El metodo", llamada.linea(), llamada.columna());
        }
        return firma == null || firma.tipoRetorno() == null ? null : new TipoResuelto(firma.tipoRetorno(), 0);
    }

    private TipoResuelto tipoDeInstancia(InstanciaObjetoZ instancia) {
        if (!tabla.esClaseConocida(instancia.tipoClase())) return null;
        List<TipoResuelto> tiposArgs = instancia.argumentos().stream().map(this::tipoDeExpresion).toList();
        Firma constructor = resolverSobrecarga(tabla.getConstructoresDe(instancia.tipoClase()), tiposArgs,
                instancia.linea(), instancia.columna(), instancia.tipoClase(), "Constructor");
        if (constructor != null) {
            control.verificar(constructor.visibilidad(), constructor.claseDeclarante(),
                    instancia.tipoClase(), "El constructor", instancia.linea(), instancia.columna());
        }
        return new TipoResuelto(instancia.tipoClase(), 0);
    }

    private TipoResuelto tipoDeArregloNuevo(ArregloNuevoZ arreglo) {
        for (NodoExprComun dim : arreglo.dimensiones()) {
            if (dim == null) continue;
            TipoResuelto tipoDim = tipoDeExpresion(dim);
            if (tipoDim != null && !INT.equals(tipoDim.base())) {
                errores.add(new ErrorSemantico(arreglo.linea(), arreglo.columna(), "Tipo incompatible",
                        "El tamaño de un arreglo debe ser 'int'"));
            }
        }
        return new TipoResuelto(arreglo.tipoBase(), arreglo.dimensiones().size());
    }

    private TipoResuelto tipoDeLlamadaSuper(LlamadaMetodoSuperZ llamada) {
        List<TipoResuelto> tiposArgs = llamada.argumentos().stream().map(this::tipoDeExpresion).toList();
        List<Firma> candidatas = tabla.getMetodosEnPadre(tabla.getNombreClase(), llamada.nombre());
        if (candidatas.isEmpty()) {
            errores.add(new ErrorSemantico(llamada.linea(), llamada.columna(), "Metodo no declarado en el padre",
                    "'" + llamada.nombre() + "' no existe en ninguna superclase de '" + tabla.getNombreClase() + "'"));
            return null;
        }
        Firma firma = resolverSobrecarga(candidatas, tiposArgs,
                llamada.linea(), llamada.columna(), llamada.nombre(), "Metodo");
        return firma == null || firma.tipoRetorno() == null ? null : new TipoResuelto(firma.tipoRetorno(), 0);
    }

    // OPERACIONES BINARIAS
    private TipoResuelto tipoResultanteBinaria(String operador, TipoResuelto izq, TipoResuelto der,
                                               NodoExprComun derExpr, int linea, int columna) {
        if (izq == null || der == null) return null;

        return switch (operador) {
            case "+" -> {
                if (STRING.equals(izq.base()) || STRING.equals(der.base())) yield new TipoResuelto(STRING, 0);
                if (esNumerico(izq.base()) && esNumerico(der.base())) yield promocionNumerica(izq, der);
                reportarIncompatible(operador, izq, der, linea, columna);
                yield null;
            }
            case "-", "*", "/", "%" -> {
                if (esNumerico(izq.base()) && esNumerico(der.base())) {
                    if (("/".equals(operador) || "%".equals(operador)) && esCeroLiteral(derExpr)) {
                        errores.add(new ErrorSemantico(linea, columna, "Division entre cero",
                                "No se puede dividir ni calcular modulo por cero"));
                        yield null;
                    }
                    yield promocionNumerica(izq, der);
                }
                reportarIncompatible(operador, izq, der, linea, columna);
                yield null;
            }
            case "<", ">", "<=", ">=" -> {
                if (esNumerico(izq.base()) && esNumerico(der.base())) yield new TipoResuelto(BOOLEAN, 0);
                reportarIncompatible(operador, izq, der, linea, columna);
                yield null;
            }
            case "==", "!=" -> {
                boolean compatibles = izq.base().equals(der.base())
                        || (esNumerico(izq.base()) && esNumerico(der.base()))
                        || NULO.equals(izq.base()) || NULO.equals(der.base())
                        || tabla.esSubtipo(izq.base(), der.base())
                        || tabla.esSubtipo(der.base(), izq.base());
                if (compatibles) yield new TipoResuelto(BOOLEAN, 0);
                reportarIncompatible(operador, izq, der, linea, columna);
                yield null;
            }
            case "&&", "||" -> {
                if (BOOLEAN.equals(izq.base()) && BOOLEAN.equals(der.base())) yield new TipoResuelto(BOOLEAN, 0);
                reportarIncompatible(operador, izq, der, linea, columna);
                yield null;
            }
            default -> null;
        };
    }

    private TipoResuelto promocionNumerica(TipoResuelto izq, TipoResuelto der) {
        return (DOUBLE.equals(izq.base()) || DOUBLE.equals(der.base()))
                ? new TipoResuelto(DOUBLE, 0) : new TipoResuelto(INT, 0);
    }

    private void reportarIncompatible(String operador, TipoResuelto izq, TipoResuelto der, int linea, int columna) {
        errores.add(new ErrorSemantico(linea, columna, "Tipo incompatible",
                "El operador '" + operador + "' no admite '" + izq.base() + "' y '" + der.base() + "'"));
    }

    // COMPATIBILIDAD
    private boolean esAsignable(TipoResuelto destino, TipoResuelto origen) {
        if (NULO.equals(origen.base())) return !esPrimitivo(destino.base());
        if (destino.dimensiones() != origen.dimensiones()) return false;
        if (destino.dimensiones() > 0) return destino.base().equals(origen.base());
        if (destino.base().equals(origen.base())) return true;
        if (tabla.esSubtipo(origen.base(), destino.base())) return true;
        return DOUBLE.equals(destino.base()) && INT.equals(origen.base());
    }

    private String ancestroComun(TipoResuelto a, TipoResuelto b) {
        if (a.dimensiones() > 0 || b.dimensiones() > 0) return null;
        for (String candidato : tabla.cadenaDe(a.base())) {
            if (tabla.esClaseConocida(candidato) && tabla.esSubtipo(b.base(), candidato)) return candidato;
        }
        return null;
    }

    // VALIDACIONES
    public void validarInicializacion(String tipoDeclarado, int dimensionesDeclaradas, NodoExprComun inicializacion) {
        if (inicializacion == null) return;

        if (inicializacion instanceof ListaLiteralZ lista) {
            TipoResuelto tipoElemento = new TipoResuelto(tipoDeclarado, Math.max(0, dimensionesDeclaradas - 1));
            for (NodoExprComun elem : lista.elementos()) {
                TipoResuelto tipoValor = tipoDeExpresion(elem);
                if (tipoValor != null && !esAsignable(tipoElemento, tipoValor)) {
                    errores.add(new ErrorSemantico(elem.linea(), elem.columna(), "Tipo incompatible",
                            "No se puede colocar un valor '" + tipoValor.base() + "' en un arreglo de '" + tipoDeclarado + "'"));
                }
            }
            return;
        }

        TipoResuelto tipoValor = tipoDeExpresion(inicializacion);
        if (tipoValor == null) return;
        if (!esAsignable(new TipoResuelto(tipoDeclarado, dimensionesDeclaradas), tipoValor)) {
            errores.add(new ErrorSemantico(inicializacion.linea(), inicializacion.columna(), "Tipo incompatible",
                    "No se puede asignar '" + tipoValor.base() + "' a una variable de tipo '" + tipoDeclarado + "'"));
        }
    }

    public void validarAsignacion(String operador, NodoExprComun destino, NodoExprComun valor) {
        if (!esLValue(destino)) {
            errores.add(new ErrorSemantico(destino.linea(), destino.columna(), "Destino invalido",
                    "El lado izquierdo de una asignacion debe ser una variable, un elemento de arreglo o un atributo"));
            return;
        }
        TipoResuelto tipoDestino = tipoDeExpresion(destino);
        TipoResuelto tipoValor = tipoDeExpresion(valor);
        if (tipoDestino == null || tipoValor == null) return;

        if ("=".equals(operador)) {
            if (!esAsignable(tipoDestino, tipoValor)) {
                errores.add(new ErrorSemantico(valor.linea(), valor.columna(), "Tipo incompatible",
                        "No se puede asignar '" + tipoValor.base() + "' a algo de tipo '" + tipoDestino.base() + "'"));
            }
            return;
        }

        String operadorBinario = switch (operador) {
            case "+=" -> "+";
            case "-=" -> "-";
            case "*=" -> "*";
            default -> null;
        };
        if (operadorBinario == null) return;

        TipoResuelto resultado = tipoResultanteBinaria(operadorBinario, tipoDestino, tipoValor,
                valor, destino.linea(), destino.columna());
        if (resultado == null) return;

        if (!esAsignable(tipoDestino, resultado)) {
            errores.add(new ErrorSemantico(valor.linea(), valor.columna(), "Tipo incompatible",
                    "El resultado de '" + operador + "' ('" + resultado.base()
                            + "') no se puede asignar al destino de tipo '" + tipoDestino.base() + "'"));
        }
    }

    public void validarCondicionBooleana(NodoExprComun condicion) {
        TipoResuelto tipo = tipoDeExpresion(condicion);
        if (tipo != null && !BOOLEAN.equals(tipo.base())) {
            errores.add(new ErrorSemantico(condicion.linea(), condicion.columna(), "Flujo invalido",
                    "La condicion debe ser 'boolean', se encontro '" + tipo.base() + "'"));
        }
    }

    public void validarRetorno(RetornoZ retorno, String tipoRetornoEsperado) {
        if (tipoRetornoEsperado == null) {
            if (retorno.valor() != null) {
                errores.add(new ErrorSemantico(retorno.linea(), retorno.columna(), "Tipo incompatible",
                        "El metodo es 'void', no debe retornar un valor"));
            }
            return;
        }
        if (retorno.valor() == null) {
            errores.add(new ErrorSemantico(retorno.linea(), retorno.columna(), "Tipo incompatible",
                    "Se esperaba retornar un valor de tipo '" + tipoRetornoEsperado + "'"));
            return;
        }
        TipoResuelto tipoValor = tipoDeExpresion(retorno.valor());
        if (tipoValor != null && !esAsignable(new TipoResuelto(tipoRetornoEsperado, 0), tipoValor)) {
            errores.add(new ErrorSemantico(retorno.linea(), retorno.columna(), "Tipo incompatible",
                    "Se esperaba retornar '" + tipoRetornoEsperado + "', se encontro '" + tipoValor.base() + "'"));
        }
    }

    public void validarTipoSwitch(NodoExprComun expresion) {
        TipoResuelto tipo = tipoDeExpresion(expresion);
        if (tipo == null) return;
        String base = tipo.base();
        if (!(INT.equals(base) || CHAR.equals(base) || STRING.equals(base) || BOOLEAN.equals(base))) {
            errores.add(new ErrorSemantico(expresion.linea(), expresion.columna(), "Tipo incompatible en switch",
                    "La expresion del switch debe ser 'int', 'char', 'String' o 'boolean', se encontro '" + base + "'"));
        }
    }

    // SOBRECARGA
    private Firma resolverSobrecarga(List<Firma> firmas, List<TipoResuelto> tiposArgs,
                                     int linea, int columna, String nombre, String tipoElemento) {
        if (firmas.isEmpty()) {
            errores.add(new ErrorSemantico(linea, columna, tipoElemento + " no declarado",
                    "'" + nombre + "' no existe"));
            return null;
        }
        if (tiposArgs.stream().anyMatch(Objects::isNull)) return null;

        for (Firma f : firmas) {
            if (coincideExacto(f, tiposArgs)) return f;
        }
        List<Firma> candidatas = firmas.stream().filter(f -> coincideConPromocion(f, tiposArgs)).toList();
        if (candidatas.size() == 1) return candidatas.get(0);
        if (candidatas.size() > 1) {
            Firma masEspecifica = elegirMasEspecifica(candidatas);
            if (masEspecifica != null) return masEspecifica;
            errores.add(new ErrorSemantico(linea, columna, "Llamada ambigua",
                    "Mas de una sobrecarga de '" + nombre + "' coincide con estos argumentos"));
            return null;
        }
        errores.add(new ErrorSemantico(linea, columna, "Llamada invalida",
                "Ninguna sobrecarga de '" + nombre + "' coincide con estos argumentos"));
        return null;
    }

    private boolean coincideExacto(Firma f, List<TipoResuelto> tiposArgs) {
        if (f.parametros().size() != tiposArgs.size()) return false;
        for (int i = 0; i < tiposArgs.size(); i++) {
            Parametro p = f.parametros().get(i);
            if (!p.tipo().equals(tiposArgs.get(i).base()) || p.dimensiones() != tiposArgs.get(i).dimensiones()) return false;
        }
        return true;
    }

    private boolean coincideConPromocion(Firma f, List<TipoResuelto> tiposArgs) {
        if (f.parametros().size() != tiposArgs.size()) return false;
        for (int i = 0; i < tiposArgs.size(); i++) {
            Parametro p = f.parametros().get(i);
            if (!esAsignable(new TipoResuelto(p.tipo(), p.dimensiones()), tiposArgs.get(i))) return false;
        }
        return true;
    }

    private Firma elegirMasEspecifica(List<Firma> candidatas) {
        for (Firma f : candidatas) {
            boolean ganaATodas = true;
            for (Firma g : candidatas) {
                if (f != g && !esMasEspecifica(f, g)) { ganaATodas = false; break; }
            }
            if (ganaATodas) return f;
        }
        return null;
    }

    private boolean esMasEspecifica(Firma f, Firma g) {
        for (int i = 0; i < f.parametros().size(); i++) {
            Parametro pf = f.parametros().get(i);
            Parametro pg = g.parametros().get(i);
            if (!esAsignable(new TipoResuelto(pg.tipo(), pg.dimensiones()),
                    new TipoResuelto(pf.tipo(), pf.dimensiones()))) return false;
        }
        return true;
    }

    // HELPERS
    private boolean esLValue(NodoExprComun expr) {
        return expr instanceof Identificador || expr instanceof AccesoArray || expr instanceof AccesoAtributo;
    }

    private boolean esCeroLiteral(NodoExprComun expr) {
        return expr instanceof LiteralEntero lit && lit.valor() == 0;
    }
}