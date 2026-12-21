package com.example.stack_over_pig2.piglatin.semantica.validadores.tipos;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.*;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.DeclaracionArregloP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.DeclaracionVariableP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Categoria: TIPOS (inferencia y compatibilidad en .pig).
 * indice de arreglo, operaciones binarias y unarias, ++/--, inicializacion de variables
 * y arreglos, asignacion, condicion booleana y 'novus X() : Y'.
 *
 * Ademas, guarda el tipo calculado de cada expresion para que el generador de cuartetas
 * lo consulte sin recalcularlo (mapa por identidad del nodo).
 */
public class ValidadorTiposPig {

    public record TipoResuelto(String base, int dimensiones) {
        public boolean esArreglo() { return dimensiones > 0; }
    }

    private static final String NUMERUS = "numerus";
    private static final String TEXTUM = "textum";
    private static final String DECIMALIS = "decimalis";
    private static final String LITTERA = "littera";
    private static final String BOOL = "bool";

    private final TablaSimbolosPig tabla;
    private final List<ErrorSemantico> errores;

    /** Tipo calculado por nodo (identidad). Lo consulta el generador de cuartetas. */
    private final Map<NodoExprComun, TipoResuelto> tiposGuardados = new IdentityHashMap<>();

    public ValidadorTiposPig(TablaSimbolosPig tabla, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.errores = errores;
    }

    // ACCESO PARA EL GENERADOR
    /** Tipo ya calculado durante la validacion, si existe. */
    public Optional<TipoResuelto> tipoGuardado(NodoExprComun expr) {
        return Optional.ofNullable(tiposGuardados.get(expr));
    }

    // INFERENCIA
    public TipoResuelto tipoDeExpresion(NodoExprComun expr) {
        if (expr == null) return null;

        TipoResuelto resultado = switch (expr) {
            case LiteralEntero e -> new TipoResuelto(NUMERUS, 0);
            case LiteralDecimal e -> new TipoResuelto(DECIMALIS, 0);
            case LiteralCadena e -> new TipoResuelto(TEXTUM, 0);
            case LiteralCaracter e -> new TipoResuelto(LITTERA, 0);
            case LiteralBool e -> new TipoResuelto(BOOL, 0);
            case UnariaP un -> tipoDeUnaria(un);
            case Identificador id -> tabla.buscarVariable(id.nombre())
                    .map(s -> new TipoResuelto(s.tipo(), s.dimensiones())).orElse(null);
            case AccesoArray a -> tipoDeAccesoArray(a);
            case Binaria b -> tipoResultanteBinaria(b.operador(), tipoDeExpresion(b.izquierda()),
                    tipoDeExpresion(b.derecha()), b.linea(), b.columna());
            case IncrementoDecremento inc -> tipoDeIncremento(inc);
            case LlamadaFuncion l -> tabla.buscarFuncion(l.nombre())
                    .map(d -> new TipoResuelto(d.tipoRetorno(), 0)).orElse(null);
            case InstanciaObjetoP inst -> {
                validarInstancia(inst);
                String tipo = inst.tipoDeclarado() != null ? inst.tipoDeclarado() : inst.tipoClase();
                yield new TipoResuelto(tipo, 0);
            }
            default -> null;
        };

        if (resultado != null) {
            tiposGuardados.put(expr, resultado);
        }
        return resultado;
    }

    private TipoResuelto tipoDeUnaria(UnariaP un) {
        TipoResuelto operando = tipoDeExpresion(un.operando());
        if (operando != null && !esNumerico(operando.base())) {
            errores.add(new ErrorSemantico(un.linea(), un.columna(), "Tipo incompatible",
                    "'-' unario requiere tipo numerico, se encontro '" + operando.base() + "'"));
            return null;
        }
        return operando;
    }

    private TipoResuelto tipoDeAccesoArray(AccesoArray a) {
        TipoResuelto tipoIndice = tipoDeExpresion(a.indice());
        if (tipoIndice != null && !NUMERUS.equals(tipoIndice.base())) {
            errores.add(new ErrorSemantico(a.linea(), a.columna(), "Tipo incompatible",
                    "El indice de un arreglo debe ser 'numerus', se encontro '" + tipoIndice.base() + "'"));
        }
        TipoResuelto tipoArreglo = tipoDeExpresion(a.arreglo());
        if (tipoArreglo == null) return null;
        if (tipoArreglo.dimensiones() == 0) {
            errores.add(new ErrorSemantico(a.linea(), a.columna(), "Tipo incompatible",
                    "No se puede indexar un valor que no es arreglo"));
            return null;
        }
        return new TipoResuelto(tipoArreglo.base(), tipoArreglo.dimensiones() - 1);
    }

    private TipoResuelto tipoDeIncremento(IncrementoDecremento inc) {
        TipoResuelto operando = tipoDeExpresion(inc.operando());
        if (operando != null && !esNumerico(operando.base())) {
            errores.add(new ErrorSemantico(inc.linea(), inc.columna(), "Tipo incompatible",
                    "'" + inc.operador() + "' requiere tipo numerico"));
            return null;
        }
        return operando;
    }

    private TipoResuelto tipoResultanteBinaria(String operador, TipoResuelto izq, TipoResuelto der,
                                               int linea, int columna) {
        if (izq == null || der == null) return null;

        return switch (operador) {
            case "+" -> {
                if (TEXTUM.equals(izq.base()) || TEXTUM.equals(der.base())) yield new TipoResuelto(TEXTUM, 0);
                if (esNumerico(izq.base()) && esNumerico(der.base())) yield promocionNumerica(izq, der);
                reportarIncompatible(operador, izq, der, linea, columna);
                yield null;
            }
            case "-", "*", "/" -> {
                if (esNumerico(izq.base()) && esNumerico(der.base())) yield promocionNumerica(izq, der);
                reportarIncompatible(operador, izq, der, linea, columna);
                yield null;
            }
            case "<", ">", "<=", ">=" -> {
                if (esNumerico(izq.base()) && esNumerico(der.base())) yield new TipoResuelto(BOOL, 0);
                reportarIncompatible(operador, izq, der, linea, columna);
                yield null;
            }
            case "==", "!=" -> {
                boolean compatibles = izq.base().equals(der.base())
                        || (esNumerico(izq.base()) && esNumerico(der.base()))
                        || esSubtipoClase(izq.base(), der.base())
                        || esSubtipoClase(der.base(), izq.base());
                if (compatibles) yield new TipoResuelto(BOOL, 0);
                reportarIncompatible(operador, izq, der, linea, columna);
                yield null;
            }
            case "&&", "||" -> {
                if (BOOL.equals(izq.base()) && BOOL.equals(der.base())) yield new TipoResuelto(BOOL, 0);
                reportarIncompatible(operador, izq, der, linea, columna);
                yield null;
            }
            default -> null;
        };
    }

    private TipoResuelto promocionNumerica(TipoResuelto izq, TipoResuelto der) {
        return (DECIMALIS.equals(izq.base()) || DECIMALIS.equals(der.base()))
                ? new TipoResuelto(DECIMALIS, 0) : new TipoResuelto(NUMERUS, 0);
    }

    private void reportarIncompatible(String operador, TipoResuelto izq, TipoResuelto der, int linea, int columna) {
        errores.add(new ErrorSemantico(linea, columna, "Tipo incompatible",
                "El operador '" + operador + "' no admite '" + izq.base() + "' y '" + der.base() + "'"));
    }

    // COMPATIBILIDAD
    public boolean esAsignable(TipoResuelto destino, TipoResuelto origen) {
        if (destino.dimensiones() != origen.dimensiones()) return false;
        if (destino.dimensiones() > 0) {
            return sonTiposEquivalentes(destino.base(), origen.base())
                    || esSubtipoClase(origen.base(), destino.base());
        }
        if (sonTiposEquivalentes(destino.base(), origen.base())) return true;
        if (DECIMALIS.equals(destino.base()) && NUMERUS.equals(origen.base())) return true;
        return esSubtipoClase(origen.base(), destino.base());
    }

    private boolean esSubtipoClase(String origen, String destino) {
        if (origen == null || destino == null) return false;
        if (origen.equals(destino)) return true;
        if (tabla.buscarClase(origen).isEmpty() || tabla.buscarClase(destino).isEmpty()) return false;
        return tabla.esSubtipo(origen, destino);
    }

    /** Dos tipos son equivalentes entre lenguajes (numerus, int y entero son lo mismo). */
    public boolean sonTiposEquivalentes(String a, String b) {
        if (a == null || b == null) return false;
        if (a.equals(b)) return true;
        return mapearTipo(a).equals(mapearTipo(b));
    }

    public String mapearTipo(String tipo) {
        if (tipo == null) return null;
        return switch (tipo) {
            case "numerus", "entero", "int" -> "NUMERICO_ENTERO";
            case "decimalis", "flotante", "double" -> "NUMERICO_DECIMAL";
            case "textum", "cadena", "String" -> "TEXTO";
            case "littera", "caracter", "char" -> "CARACTER";
            case "bool", "boolean" -> "BOOLEANO";
            default -> tipo;
        };
    }

    // VALIDACIONES
    public void validarInicializacion(DeclaracionVariableP d) {
        if (d.inicializacion() == null) return;

        TipoResuelto tipoDestino = new TipoResuelto(d.tipo(), 0);
        TipoResuelto tipoValor = tipoDeExpresion(d.inicializacion());
        if (tipoValor == null) return;

        if (!esAsignable(tipoDestino, tipoValor)) {
            errores.add(new ErrorSemantico(d.inicializacion().linea(), d.inicializacion().columna(),
                    "Tipo incompatible",
                    "No se puede asignar '" + tipoValor.base() + "' a '" + d.tipo() + "'"));
        }
    }

    public void validarInicializacionArreglo(DeclaracionArregloP d) {
        if (d.inicializacion() == null || d.inicializacion().isEmpty()) return;

        TipoResuelto tipoElemento = new TipoResuelto(d.tipo(), 0);
        for (NodoExprComun e : d.inicializacion()) {
            TipoResuelto tipoValor = tipoDeExpresion(e);
            if (tipoValor == null) continue;
            if (!esAsignable(tipoElemento, tipoValor)) {
                errores.add(new ErrorSemantico(e.linea(), e.columna(), "Tipo incompatible",
                        "No se puede colocar '" + tipoValor.base() + "' en un arreglo de '" + d.tipo() + "'"));
            }
        }
    }

    public void validarAsignacion(NodoExprComun destino, NodoExprComun valor) {
        TipoResuelto tipoDestino = tipoDeExpresion(destino);
        TipoResuelto tipoValor = tipoDeExpresion(valor);
        if (tipoDestino == null || tipoValor == null) return;

        if (!esAsignable(tipoDestino, tipoValor)) {
            errores.add(new ErrorSemantico(valor.linea(), valor.columna(), "Tipo incompatible",
                    "No se puede asignar '" + tipoValor.base() + "' a '" + tipoDestino.base() + "'"));
        }
    }

    public void validarCondicionBooleana(NodoExprComun condicion) {
        TipoResuelto tipo = tipoDeExpresion(condicion);
        if (tipo != null && !BOOL.equals(tipo.base())) {
            errores.add(new ErrorSemantico(condicion.linea(), condicion.columna(), "Flujo invalido",
                    "La condicion debe ser 'bool', se encontro '" + tipo.base() + "'"));
        }
    }

    // HELPERS
    private boolean esNumerico(String tipo) {
        return NUMERUS.equals(tipo) || DECIMALIS.equals(tipo)
                || "entero".equals(tipo) || "flotante".equals(tipo)
                || "int".equals(tipo) || "double".equals(tipo);
    }

    private void validarInstancia(InstanciaObjetoP inst) {
        if (inst.tipoDeclarado() == null) return;

        if (tabla.buscarClase(inst.tipoDeclarado()).isEmpty()) {
            errores.add(new ErrorSemantico(inst.linea(), inst.columna(), "Tipo declarado desconocido",
                    "'" + inst.tipoDeclarado() + "' no corresponde a ninguna clase conocida"));
            return;
        }
        if (!inst.tipoClase().equals(inst.tipoDeclarado())
                && !tabla.esSubtipo(inst.tipoClase(), inst.tipoDeclarado())) {
            errores.add(new ErrorSemantico(inst.linea(), inst.columna(), "Subtipo invalido",
                    "'" + inst.tipoClase() + "' no es subtipo de '" + inst.tipoDeclarado() + "'"));
        }
    }
}