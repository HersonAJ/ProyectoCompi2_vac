package com.example.stack_over_pig2.Y.semantica.validadores.tipos;

import com.example.stack_over_pig2.Y.ast.nodos.expr.Leer;
import com.example.stack_over_pig2.Y.ast.nodos.expr.Unaria;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.IncrementoDecremento;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.Retorno;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.DefinicionEstructura;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.DefinicionFuncion;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.Parametro;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.SimboloVariableY;
import com.example.stack_over_pig2.Y.semantica.tabla_simbolos.TablaSimbolosY;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.expr.*;

import java.util.List;
import java.util.Optional;

/**
 * Categoria: TIPOS (inferencia y compatibilidad en .y).
 *   - indice de arreglo no entero / fuera de rango  -> tipoDeAccesoArray, validarRangoIndice
 *   - Acceso a atributo invalido                    -> tipoDeAccesoAtributo
 *   - Operaciones logicas, relacionales, numericas  -> tipoDeBinaria
 *   - Negacion                                      -> tipoDeUnaria
 *   - Inicializacion, condicion, retorno, llamada   -> validarInicializacion, validarCondicionBooleana,
 *                                                      validarRetorno, validarLlamada
 *   - Asignacion e incremento/decremento            -> validarAsignacion, validarIncrementoDecremento
 */
public class ValidadorTipos {

    private final TablaSimbolosY tabla;
    private final List<ErrorSemantico> errores;

    public ValidadorTipos(TablaSimbolosY tabla, List<ErrorSemantico> errores) {
        this.tabla = tabla;
        this.errores = errores;
    }

    // INFERENCIA
    /** Tipo de una expresion, o null si no se puede inferir. */
    public String tipoDeExpresion(NodoExprComun e) {
        if (e == null) return null;

        if (e instanceof LiteralEntero) return "entero";
        if (e instanceof LiteralDecimal) return "flotante";
        if (e instanceof LiteralCadena) return "cadena";
        if (e instanceof LiteralCaracter) return "caracter";
        if (e instanceof LiteralBool) return "bool";

        if (e instanceof Identificador id) return tipoDeIdentificador(id);
        if (e instanceof AccesoArray a) return tipoDeAccesoArray(a);
        if (e instanceof AccesoAtributo a) return tipoDeAccesoAtributo(a);
        if (e instanceof Binaria b) return tipoDeBinaria(b);
        if (e instanceof Unaria u) return tipoDeUnaria(u);
        if (e instanceof LlamadaFuncion l) return tipoDeLlamada(l);
        if (e instanceof com.example.stack_over_pig2.comun.expr.IncrementoDecremento inc) {
            return tipoNumericoDe(inc.operador(), inc.operando(), inc.linea(), inc.columna());
        }
        if (e instanceof Leer) return null;
        return null;
    }

    private String tipoDeIdentificador(Identificador id) {
        Optional<SimboloVariableY> simbolo = tabla.buscarVariableY(id.nombre());
        if (simbolo.isEmpty()) return null;
        SimboloVariableY v = simbolo.get();
        return v.esEstructura() ? v.tipoEstructura() : v.tipo();
    }

    private String tipoDeAccesoArray(AccesoArray acceso) {
        String tipoIndice = tipoDeExpresion(acceso.indice());
        if (tipoIndice != null && !tipoIndice.equals("entero")) {
            errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(),
                    "Tipo incompatible en indice",
                    "El indice de un arreglo debe ser 'entero', se encontro '" + tipoIndice + "'"));
        }
        validarRangoIndice(acceso);
        return tipoDeExpresion(acceso.arreglo());
    }

    /** Solo aplica si el indice es literal, el arreglo es un identificador y su tamaño es conocido. */
    private void validarRangoIndice(AccesoArray acceso) {
        if (!(acceso.indice() instanceof LiteralEntero lit)) return;
        if (!(acceso.arreglo() instanceof Identificador id)) return;

        Optional<SimboloVariableY> simboloOpt = tabla.buscarVariableY(id.nombre());
        if (simboloOpt.isEmpty()) return;
        SimboloVariableY simbolo = simboloOpt.get();
        if (!simbolo.esArreglo() || simbolo.tamanos().isEmpty()) return;

        int indice = lit.valor();
        if (indice < 0) {
            errores.add(new ErrorSemantico(acceso.indice().linea(), acceso.indice().columna(),
                    "indice fuera de rango", "El indice no puede ser negativo: " + indice));
            return;
        }
        int tamano = simbolo.tamanos().get(0);
        if (indice >= tamano) {
            errores.add(new ErrorSemantico(acceso.indice().linea(), acceso.indice().columna(),
                    "indice fuera de rango",
                    "El indice " + indice + " excede el tamaño del arreglo '" + id.nombre()
                            + "' (tamaño " + tamano + ")"));
        }
    }

    private String tipoDeAccesoAtributo(AccesoAtributo acceso) {
        String tipoObjeto = tipoDeExpresion(acceso.objeto());
        if (tipoObjeto == null) return null;

        Optional<DefinicionEstructura> def = tabla.buscarEstructura(tipoObjeto);
        if (def.isEmpty()) {
            errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(),
                    "Acceso a atributo invalido", "'" + tipoObjeto + "' no es una estructura"));
            return null;
        }
        String tipoAtributo = def.get().atributos().get(acceso.atributo());
        if (tipoAtributo == null) {
            errores.add(new ErrorSemantico(acceso.linea(), acceso.columna(), "Atributo no encontrado",
                    "La estructura '" + tipoObjeto + "' no tiene un atributo '" + acceso.atributo() + "'"));
            return null;
        }
        return tipoAtributo;
    }

    private String tipoDeBinaria(Binaria bin) {
        String tipoIzq = tipoDeExpresion(bin.izquierda());
        String tipoDer = tipoDeExpresion(bin.derecha());
        if (tipoIzq == null || tipoDer == null) return null;

        String operador = bin.operador();

        if (operador.equals("&&") || operador.equals("||")) {
            if (!tipoIzq.equals("bool") || !tipoDer.equals("bool")) {
                errores.add(new ErrorSemantico(bin.linea(), bin.columna(), "Tipo incompatible en operacion logica",
                        "El operador '" + operador + "' requiere 'bool', se encontro '" + tipoIzq + "' y '" + tipoDer + "'"));
                return null;
            }
            return "bool";
        }

        if (operador.equals("==") || operador.equals("!=") || operador.equals("<") || operador.equals(">")
                || operador.equals("<=") || operador.equals(">=")) {
            if (!sonCompatibles(tipoIzq, tipoDer)) {
                errores.add(new ErrorSemantico(bin.linea(), bin.columna(), "Tipo incompatible en comparacion",
                        "No se puede comparar '" + tipoIzq + "' con '" + tipoDer + "'"));
                return null;
            }
            return "bool";
        }

        if (operador.equals("+") && (tipoIzq.equals("cadena") || tipoDer.equals("cadena"))) {
            return "cadena";   // concatenacion
        }

        if (!esNumerico(tipoIzq) || !esNumerico(tipoDer)) {
            errores.add(new ErrorSemantico(bin.linea(), bin.columna(), "Tipo incompatible en operacion numerica",
                    "El operador '" + operador + "' requiere tipos numericos, se encontro '" + tipoIzq + "' y '" + tipoDer + "'"));
            return null;
        }
        return (tipoIzq.equals("flotante") || tipoDer.equals("flotante")) ? "flotante" : "entero";
    }

    private String tipoDeUnaria(Unaria unaria) {
        String tipoOperando = tipoDeExpresion(unaria.operando());
        if (tipoOperando == null) return null;

        if (unaria.operador().equals("!")) {
            if (!tipoOperando.equals("bool")) {
                errores.add(new ErrorSemantico(unaria.linea(), unaria.columna(), "Tipo incompatible de negacion",
                        "El operador '!' requiere 'bool', se encontro '" + tipoOperando + "'"));
                return null;
            }
            return "bool";
        }
        if (unaria.operador().equals("-")) {
            if (!esNumerico(tipoOperando)) {
                errores.add(new ErrorSemantico(unaria.linea(), unaria.columna(), "Tipo incompatible en negacion aritmetica",
                        "El operador '-' requiere tipo numerico, se encontro '" + tipoOperando + "'"));
                return null;
            }
            return tipoOperando;
        }
        if (unaria.operador().equals("++") || unaria.operador().equals("--")) {
            return tipoNumericoDe(unaria.operador(), unaria.operando(), unaria.linea(), unaria.columna());
        }
        return null;
    }

    /** ++ / -- usados como expresion: el operando debe ser numerico. */
    private String tipoNumericoDe(String operador, NodoExprComun operando, int linea, int columna) {
        String tipo = tipoDeExpresion(operando);
        if (tipo == null) return null;
        if (!esNumerico(tipo)) {
            errores.add(new ErrorSemantico(linea, columna, "Tipo incompatible en incremento/decremento",
                    "El operador '" + operador + "' requiere tipo numerico, se encontro '" + tipo + "'"));
            return null;
        }
        return tipo;
    }

    private String tipoDeLlamada(LlamadaFuncion llamada) {
        return tabla.buscarFuncion(llamada.nombre()).map(DefinicionFuncion::tipoRetorno).orElse(null);
    }

    // HELPERS
    private boolean esNumerico(String tipo) {
        return tipo != null && (tipo.equals("entero") || tipo.equals("flotante"));
    }

    private boolean sonCompatibles(String a, String b) {
        if (esNumerico(a) && esNumerico(b)) return true;
        return a.equals(b);
    }

    /** Mismo tipo; destino 'cadena' acepta todo; destino 'flotante' acepta 'entero'. */
    public boolean esAsignableA(String tipoDestino, String tipoOrigen) {
        if (tipoDestino == null || tipoOrigen == null) return false;
        if (tipoDestino.equals(tipoOrigen)) return true;
        if (tipoDestino.equals("cadena")) return true;
        return tipoDestino.equals("flotante") && tipoOrigen.equals("entero");
    }

    // VALIDACIONES
    public void validarInicializacion(String tipoDeclarado, NodoExprComun inicializacion) {
        if (inicializacion == null) return;
        String tipoExpr = tipoDeExpresion(inicializacion);
        if (tipoExpr == null) return;
        if (!esAsignableA(tipoDeclarado, tipoExpr)) {
            errores.add(new ErrorSemantico(inicializacion.linea(), inicializacion.columna(),
                    "Tipo incompatible en inicializacion",
                    "No se puede asignar '" + tipoExpr + "' a una variable de tipo '" + tipoDeclarado + "'"));
        }
    }

    public void validarCondicionBooleana(NodoExprComun condicion) {
        if (condicion == null) return;
        String tipo = tipoDeExpresion(condicion);
        if (tipo == null) return;
        if (!tipo.equals("bool")) {
            errores.add(new ErrorSemantico(condicion.linea(), condicion.columna(),
                    "Tipo incompatible en condicion",
                    "La condicion debe ser 'bool', se encontro '" + tipo + "'"));
        }
    }

    public void validarRetorno(Retorno retorno, String tipoRetornoEsperado) {
        if (tipoRetornoEsperado == null) {
            if (retorno.valor() != null) {
                errores.add(new ErrorSemantico(retorno.linea(), retorno.columna(), "Retorno incompatible",
                        "La funcion no declara tipo de retorno, pero se esta retornando un valor"));
            }
            return;
        }
        String tipoValor = tipoDeExpresion(retorno.valor());
        if (tipoValor == null) return;
        if (!esAsignableA(tipoRetornoEsperado, tipoValor)) {
            errores.add(new ErrorSemantico(retorno.linea(), retorno.columna(), "Tipo incompatible de retorno",
                    "Se esperaba '" + tipoRetornoEsperado + "', se encontro '" + tipoValor + "'"));
        }
    }

    public void validarLlamada(LlamadaFuncion llamada, DefinicionFuncion definicion) {
        if (llamada == null || definicion == null) return;

        List<NodoExprComun> argumentos = llamada.argumentos();
        List<Parametro> params = definicion.parametros();

        if (argumentos.size() != params.size()) {
            errores.add(new ErrorSemantico(llamada.linea(), llamada.columna(), "Argumentos incorrectos",
                    "La funcion '" + definicion.nombre() + "' espera  " + params.size()
                            + " argumentos, se encontraron " + argumentos.size()));
            return;
        }
        for (int i = 0; i < argumentos.size(); i++) {
            NodoExprComun arg = argumentos.get(i);
            Parametro parametro = params.get(i);

            String tipoArg = tipoDeExpresion(arg);
            if (tipoArg == null) continue;

            String tipoParam = parametro.tipo() != null ? parametro.tipo() : parametro.tipoEstructura();
            if (!esAsignableA(tipoParam, tipoArg)) {
                errores.add(new ErrorSemantico(arg.linea(), arg.columna(), "Argumento incompatible",
                        "El argumento " + (i + 1) + " de '" + definicion.nombre()
                                + "' espera '" + tipoParam + "', se encontro '" + tipoArg + "'"));
            }
        }
    }

    /** Valida las llamadas a funcion dentro de una expresion (recursivo). */
    public void validarLlamadasEnExpresion(NodoExprComun expr) {
        if (expr == null) return;

        if (expr instanceof LlamadaFuncion llamada) {
            tabla.buscarFuncion(llamada.nombre()).ifPresent(d -> validarLlamada(llamada, d));
            for (NodoExprComun arg : llamada.argumentos()) validarLlamadasEnExpresion(arg);
        } else if (expr instanceof Binaria bin) {
            validarLlamadasEnExpresion(bin.izquierda());
            validarLlamadasEnExpresion(bin.derecha());
        } else if (expr instanceof Unaria un) {
            validarLlamadasEnExpresion(un.operando());
        } else if (expr instanceof AccesoArray arr) {
            validarLlamadasEnExpresion(arr.arreglo());
            validarLlamadasEnExpresion(arr.indice());
        } else if (expr instanceof AccesoAtributo atr) {
            validarLlamadasEnExpresion(atr.objeto());
        }
    }

    public void validarAsignacion(NodoExprComun destino, NodoExprComun valor, int linea, int columna) {
        String tipoDestino = tipoDeExpresion(destino);
        String tipoValor = tipoDeExpresion(valor);
        if (tipoDestino == null || tipoValor == null) return;
        if (!esAsignableA(tipoDestino, tipoValor)) {
            errores.add(new ErrorSemantico(linea, columna, "Tipo incompatible en asignacion",
                    "No se puede asignar '" + tipoValor + "' a una variable de tipo '" + tipoDestino + "'"));
        }
    }

    /** ++ / -- como sentencia: el operando debe ser numerico. */
    public void validarIncrementoDecremento(IncrementoDecremento inc) {
        String tipo = tipoDeExpresion(inc.destino());
        if (tipo == null) return;
        if (!esNumerico(tipo)) {
            errores.add(new ErrorSemantico(inc.linea(), inc.columna(),
                    "Tipo incompatible en incremento/decremento",
                    "El operador '" + inc.operador() + "' requiere tipo numerico, se encontro '" + tipo + "'"));
        }
    }
}