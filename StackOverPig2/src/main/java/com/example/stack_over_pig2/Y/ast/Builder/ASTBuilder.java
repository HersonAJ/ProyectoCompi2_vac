package com.example.stack_over_pig2.Y.ast.Builder;

import com.example.stack_over_pig2.Y.ast.nodos.*;
import com.example.stack_over_pig2.Y.ast.nodos.expr.*;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.*;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.IncrementoDecremento;
import com.example.stack_over_pig2.Y.ast.nodos.sentencias.Leer;
import com.example.stack_over_pig2.comun.NodoAST;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras;
import com.example.stack_over_pig2.comun.sentencias.CicloMientras;
import com.example.y.analizador.gramatica.YParser;
import com.example.y.analizador.gramatica.YParserBaseVisitor;

import java.util.ArrayList;
import java.util.List;

public class ASTBuilder extends YParserBaseVisitor<NodoAST> {

    // Regla inicial: junta estructuras y funciones del programa
    @Override
    public NodoAST visitPrograma(YParser.ProgramaContext ctx) {
        // Estructuras (opcional)
        List<NodoEstructura> estructuras = new ArrayList<>();
        if (ctx.seccionEstructuras() != null) {
            for (YParser.DefinicionEstructuraContext d : ctx.seccionEstructuras().definicionEstructura()) {
                NodoAST nodo = visit(d);
                if (nodo instanceof NodoEstructura) {
                    estructuras.add((NodoEstructura) nodo);
                }
            }
        }

        List<NodoFuncion> funciones = new ArrayList<>();
        if (ctx.seccionFunciones() != null) {
            for (YParser.DefinicionFuncionContext f : ctx.seccionFunciones().definicionFuncion()) {
                NodoAST nodo = visit(f);
                if (nodo instanceof NodoFuncion) {
                    funciones.add((NodoFuncion) nodo);
                }
            }
        }
        return new NodoProgramaY.Programa(linea(ctx), columna(ctx), estructuras, funciones);
    }

    //estructuras
    @Override
    public NodoAST visitSeccionEstructuras(YParser.SeccionEstructurasContext ctx) {
        return null;
    }

    // 'estructura Nombre: ...'  ->  NodoEstructura con sus atributos
    @Override
    public NodoAST visitDefinicionEstructura(YParser.DefinicionEstructuraContext ctx) {
        if (ctx.ID() == null) {
            return null;
        }

        List<NodoAtributo> atributos = new ArrayList<>();
        for (YParser.AtributoEstructuraContext a : ctx.atributoEstructura()) {
            NodoAST nodo = visit(a);
            if (nodo instanceof NodoAtributo) {
                atributos.add((NodoAtributo) nodo);
            }
        }
        return new NodoEstructura.Estructura(linea(ctx), columna(ctx), ctx.ID().getText(), atributos);
    }

    //Atributo de estructura: primitivo, arreglo o estructura anidada.
    @Override
    public NodoAST visitAtributoEstructura(YParser.AtributoEstructuraContext ctx) {
        if (ctx.tipo() != null && !ctx.ID().isEmpty()) {
            String tipoPrimitivo = normalizarTipo(ctx.tipo().getText());
            String nombre = ctx.ID(0).getText();
            int tamanoArreglo = -1;

            if (ctx.ENTERO_LIT() != null) {
                try {
                    tamanoArreglo = Integer.parseInt(ctx.ENTERO_LIT().getText());
                } catch (NumberFormatException e) {
                    return null;
                }
            }

            return new NodoAtributo.Atributo(linea(ctx), columna(ctx), tipoPrimitivo, null, nombre, tamanoArreglo);
        }

        if (ctx.ID().size() == 2) {
            return new NodoAtributo.Atributo(linea(ctx), columna(ctx), null, ctx.ID(0).getText(), ctx.ID(1).getText(), -1);
        }

        return null;
    }

    @Override
    public NodoAST visitSeccionFunciones(YParser.SeccionFuncionesContext ctx) {
        return null;
    }

    // 'definir f(...) -> tipo: ...'  ->  NodoFuncion con parametros y cuerpo.
    @Override
    public NodoAST visitDefinicionFuncion(YParser.DefinicionFuncionContext ctx) {
        if (ctx.ID() == null) {
            return null;
        }
        String nombre = ctx.ID().getText();
        //tipo de retorno opcional
        String tipoRetorno = null;
        if (ctx.tipo() != null) {
            tipoRetorno = normalizarTipo(ctx.tipo().getText());
        }
        List<NodoParametro> parametros = new ArrayList<>();
        if (ctx.parametros() != null) {
            for (YParser.ParametroContext p : ctx.parametros().parametro()) {
                NodoAST nodo = visit(p);
                if (nodo instanceof NodoParametro) {
                    parametros.add((NodoParametro) nodo);
                }
            }
        }

        List<NodoSentenciaComun> cuerpo = construirCuerpoDeFuncion(ctx.cuerpoFuncion());
        return new NodoFuncion.Funcion(linea(ctx), columna(ctx), nombre, parametros, tipoRetorno, cuerpo);
    }

    // Parametro: por valor, arreglo por referencia o estructura por referencia.
    @Override
    public NodoAST visitParametro(YParser.ParametroContext ctx) {
        //caso: [] tipo ID -> arreglo por referencia
        if (ctx.COR_IZQ() != null && ctx.tipo() != null) {
            return new NodoParametro.Parametro(linea(ctx), columna(ctx),
                    normalizarTipo(ctx.tipo().getText()), null, ctx.ID(0).getText(), true, false);
        }

        //caso: tipo ID -> valor
        if (ctx.tipo() != null) {
            return new NodoParametro.Parametro(linea(ctx), columna(ctx),
                    normalizarTipo(ctx.tipo().getText()), null, ctx.ID(0).getText(), false, false);
        }

        //caso: {} Tipo ID -> estructura
        if (ctx.LLAVE_IZQ() != null && ctx.ID().size() == 2) {
            return new NodoParametro.Parametro(linea(ctx), columna(ctx),
                    null, ctx.ID(0).getText(), ctx.ID(1).getText(), false, true);
        }
        return null;
    }

    @Override
    public NodoAST visitCuerpoFuncion(YParser.CuerpoFuncionContext ctx) {
        return null;
    }

    @Override
    public NodoAST visitBloque(YParser.BloqueContext ctx) {
        return null;
    }

    // Convierte las instrucciones del cuerpo de una función en lista de nodos
    private List<NodoSentenciaComun> construirCuerpoDeFuncion(YParser.CuerpoFuncionContext ctx) {
        List<NodoSentenciaComun> cuerpo = new ArrayList<>();
        if (ctx == null) {
            return cuerpo;
        }
        for (YParser.InstruccionContext i : ctx.instruccion()) {
            NodoAST nodo = visit(i);
            if (nodo instanceof NodoSentenciaComun) {
                cuerpo.add((NodoSentenciaComun) nodo);
            }
        }
        return  cuerpo;
    }

    // Convierte las instrucciones de un bloque en lista de nodos.
    private List<NodoSentenciaComun> construirBloque(YParser.BloqueContext ctx) {
        List<NodoSentenciaComun> cuerpo = new ArrayList<>();
        if (ctx == null) {
            return cuerpo;
        }
        for (YParser.InstruccionContext i : ctx.instruccion()) {
            NodoAST nodo = visit(i);
            if (nodo instanceof NodoSentenciaComun) {
                cuerpo.add((NodoSentenciaComun) nodo);
            }
        }
        return cuerpo;
    }

    // Regla contenedora: delega al hijo real. Detecta estructura local
    @Override
    public NodoAST visitInstruccion(YParser.InstruccionContext ctx) {
        var hijo = ctx.getChild(0);
        if (hijo == null) {
            return null;
        }

        if (hijo instanceof YParser.DefinicionEstructuraContext defCtx) {
            NodoAST nodo = visit(defCtx);
            if (nodo instanceof NodoEstructura.Estructura estructura) {
                return new DeclaracionEstructuraLocal(
                        linea(ctx), columna(ctx), estructura);
            }
            return null;
        }

        return visit(hijo);
    }

    // Declaraciones: variable, arreglo, matriz o instancia de estructura
    @Override
    public NodoAST visitDeclaracion(YParser.DeclaracionContext ctx) {
        // tipo ID
        if (ctx.tipo() != null && ctx.ID().size() == 1 && ctx.COR_IZQ().isEmpty()) {
            String tipo = normalizarTipo(ctx.tipo().getText());
            String nombre = ctx.ID(0).getText();
            NodoExprComun inicializacion = ctx.expresion() != null ? (NodoExprComun) visit(ctx.expresion()) : null;
            return new DeclaracionVariable(linea(ctx), columna(ctx), tipo, nombre, inicializacion);
        }

        // tipo ID [ n ]  (arreglo 1D)
        if (ctx.tipo() != null && ctx.COR_IZQ().size() == 1) {
            String tipo = normalizarTipo(ctx.tipo().getText());
            String nombre = ctx.ID(0).getText();
            int tamano = Integer.parseInt(ctx.ENTERO_LIT(0).getText());

            List<NodoExprComun> inicializacion = new ArrayList<>();
            if (ctx.listaExpresiones() != null) {
                for (YParser.ExpresionContext e : ctx.listaExpresiones().expresion()) {
                    NodoAST nodo = visit(e);
                    if (nodo instanceof NodoExprComun) {
                        inicializacion.add((NodoExprComun) nodo);
                    }
                }
            }

            return new DeclaracionArreglo(linea(ctx), columna(ctx),tipo, nombre, tamano, inicializacion);
        }

        // tipo ID [ n ][ m ]  (matriz)
        if (ctx.tipo() != null && ctx.COR_IZQ().size() == 2) {
            String tipo = normalizarTipo(ctx.tipo().getText());
            String nombre = ctx.ID(0).getText();
            int filas = Integer.parseInt(ctx.ENTERO_LIT(0).getText());
            int columnas = Integer.parseInt(ctx.ENTERO_LIT(1).getText());

            List<List<NodoExprComun>> inicializacion = null;
            if (ctx.listaMatriz() != null) {
                inicializacion = new ArrayList<>();
                for (YParser.ListaExpresionesContext filaCtx : ctx.listaMatriz().listaExpresiones()) {
                    List<NodoExprComun> fila = new ArrayList<>();
                    for (YParser.ExpresionContext e : filaCtx.expresion()) {
                        NodoAST nodo = visit(e);
                        if (nodo instanceof NodoExprComun expr) {
                            fila.add(expr);
                        }
                    }
                    inicializacion.add(fila);
                }
            }

            return new DeclaracionMatriz(linea(ctx), columna(ctx),
                    tipo, nombre, filas, columnas, inicializacion);
        }

        // ID ID  (instancia de estructura)
        if (ctx.tipo() == null && ctx.ID().size() == 2) {
            String tipoEstructura = ctx.ID(0).getText();
            String nombre = ctx.ID(1).getText();

            List<NodoExprComun> inicializacion = new ArrayList<>();
            if (ctx.listaExpresiones() != null) {
                for (YParser.ExpresionContext e : ctx.listaExpresiones().expresion()) {
                    NodoAST nodo = visit(e);
                    if (nodo instanceof NodoExprComun) {
                        inicializacion.add((NodoExprComun) nodo);
                    }
                }
            }
            return new DeclaracionEstructura(linea(ctx), columna(ctx), tipoEstructura, nombre, inicializacion);
        }
        return null;
    }

    @Override
    public NodoAST visitListaExpresiones(YParser.ListaExpresionesContext ctx) {
        return null;
    }

    // 'destino = valor'  ->  NodoSentencia.Asignacion
    @Override
    public NodoAST visitAsignacion(YParser.AsignacionContext ctx) {
        NodoExprComun destino = (NodoExprComun) visit(ctx.accesoVariable());
        NodoExprComun valor = (NodoExprComun) visit(ctx.expresion());
        if (destino == null || valor == null) {
            return null;
        }
        return new Asignacion(linea(ctx), columna(ctx), destino, valor);
    }

    // 'destino++' o 'destino--'  ->  NodoSentencia.IncrementoDecremento
    @Override
    public NodoAST visitIncrementoDecremento(YParser.IncrementoDecrementoContext ctx) {
        NodoExprComun destino = (NodoExprComun) visit(ctx.accesoVariable());
        if (destino == null) {
            return null;
        }
        String operador = ctx.INCREMENTO() != null ? "++" : "--";
        return new IncrementoDecremento(linea(ctx), columna(ctx), operador, destino);
    }

    // 'retornar expr' o 'retornar'  ->  NodoSentencia.Retorno.
    @Override
    public NodoAST visitRetorno(YParser.RetornoContext ctx) {
        NodoExprComun valor = ctx.expresion() != null
                ? (NodoExprComun) visit(ctx.expresion())
                : null;
        return new Retorno(linea(ctx), columna(ctx), valor);
    }

    // 'imprimir(expr)'  ->  NodoSentencia.Imprimir
    @Override
    public NodoAST visitImprimir(YParser.ImprimirContext ctx) {
        NodoExprComun valor = (NodoExprComun) visit(ctx.expresion());
        if (valor == null) {
            return null;
        }
        return new Imprimir(linea(ctx), columna(ctx), valor);
    }

    // 'leer()' como sentencia  ->  NodoSentencia.Leer
    @Override
    public NodoAST visitLeer(YParser.LeerContext ctx) {
        return new Leer(linea(ctx), columna(ctx));
    }

    // 'leer()' como expresión  ->  NodoExpr.Leer
    @Override
    public NodoAST visitExprLeer(YParser.ExprLeerContext ctx) {
        return new com.example.stack_over_pig2.Y.ast.nodos.expr.Leer(linea(ctx), columna(ctx));
    }

    // 'romper'  ->  NodoSentencia.Romper
    @Override
    public NodoAST visitRomper(YParser.RomperContext ctx) {
        return new Romper(linea(ctx), columna(ctx));
    }

    // 'continuar'  ->  NodoSentencia.Continuar
    @Override
    public NodoAST visitContinuar(YParser.ContinuarContext ctx) {
        return new Continuar(linea(ctx), columna(ctx));
    }

    // '(expr)'  ->  devuelve la expresión interna
    @Override
    public NodoAST visitExprParentesis(YParser.ExprParentesisContext ctx) {
        return visit(ctx.expresion());
    }

    // Literal como expresion.
    @Override
    public NodoAST visitExprLiteral(YParser.ExprLiteralContext ctx) {
        return visit(ctx.literal());
    }

    // Acceso variable como expresion.
    @Override
    public NodoAST visitExprAcceso(YParser.ExprAccesoContext ctx) {
        return visit(ctx.accesoVariable());
    }

    // Literal: entero, flotante, cadena, caracter o bool.
    @Override
    public NodoAST visitLiteral(YParser.LiteralContext ctx) {
        if (ctx.ENTERO_LIT() != null) {
            return new LiteralEntero(linea(ctx), columna(ctx), Integer.parseInt(ctx.ENTERO_LIT().getText()));
        }
        if (ctx.FLOTANTE_LIT() != null) {
            return new LiteralDecimal(linea(ctx), columna(ctx), Double.parseDouble(ctx.FLOTANTE_LIT().getText()));
        }
        if (ctx.CADENA_LIT() != null) {
            String texto = ctx.CADENA_LIT().getText();
            return new LiteralCadena(linea(ctx), columna(ctx), texto.substring(1, texto.length() -1));
        }
        if (ctx.CARACTER_LIT() != null) {
            String texto = ctx.CARACTER_LIT().getText();
            return new LiteralCaracter(linea(ctx),columna(ctx), texto.charAt(1));
        }
        if (ctx.VERDADERO() != null) {
            return new LiteralBool(linea(ctx), columna(ctx), true);
        }
        if (ctx.FALSO() != null) {
            return new LiteralBool(linea(ctx), columna(ctx), false);
        }
        return null;
    }

    // Acceso encadenado: 'a', 'a.b', 'a[i]', 'a.b[i].c', ...
    @Override
    public NodoAST visitAccesoVariable(YParser.AccesoVariableContext ctx) {
        NodoExprComun base = new Identificador(linea(ctx), columna(ctx), ctx.ID(0).getText());

        //recorrer los accesos encadenados .atributo o [indice]
        int totalHijos = ctx.getChildCount();
        for (int i  = 1; i < totalHijos; i++) {
            org.antlr.v4.runtime.tree.ParseTree hijo = ctx.getChild(i);

            // atributo
            if (hijo instanceof org.antlr.v4.runtime.tree.TerminalNode tn) {
                if (tn.getSymbol().getType() == YParser.PUNTO) {
                    //el siguiente hijo es el id del atributo
                    org.antlr.v4.runtime.tree.ParseTree sig = ctx.getChild(i + 1);
                    if (sig instanceof org.antlr.v4.runtime.tree.TerminalNode idAttr) {
                        base = new AccesoAtributo(linea(ctx), columna(ctx), base, idAttr.getText());
                        i++;
                    }
                }
            }
            //[indice]
            else if (hijo instanceof YParser.ExpresionContext expCtx) {
                NodoExprComun indice = (NodoExprComun) visit(expCtx);
                if (indice != null) {
                    base = new AccesoArray(linea(ctx), columna(ctx), base, indice);
                }
            }
        }
        return base;
    }

    // 'a + b' o 'a - b'
    @Override
    public NodoAST visitExprSumaResta(YParser.ExprSumaRestaContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    // 'a * b' o 'a / b'.
    @Override
    public NodoAST visitExprMultiplicacion(YParser.ExprMultiplicacionContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    // 'a < b', 'a > b', 'a <= b' o 'a >= b'
    @Override
    public NodoAST visitExprRelacional(YParser.ExprRelacionalContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    // 'a == b' o 'a != b'
    @Override
    public NodoAST visitExprIgualdad(YParser.ExprIgualdadContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    // 'a && b'
    @Override
    public NodoAST visitExprAnd(YParser.ExprAndContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), "&&");
    }

    // 'a || b'
    @Override
    public NodoAST visitExprOr(YParser.ExprOrContext ctx) {
        return construirBinaria(ctx,ctx.expresion(0), ctx.expresion(1), "||");
    }

    // Construye un NodoExpr.Binaria a partir de dos subexpresiones
    private NodoExprComun construirBinaria(org.antlr.v4.runtime.ParserRuleContext ctx,
                                      YParser.ExpresionContext izqCtx,
                                      YParser.ExpresionContext derCtx,
                                      String operador) {
        if (izqCtx == null || derCtx == null) {
            return null;
        }
        NodoExprComun izq = (NodoExprComun) visit(izqCtx);
        NodoExprComun der = (NodoExprComun) visit(derCtx);
        if (izq == null || der == null) {
            return  null;
        }
        return new Binaria(linea(ctx), columna(ctx), operador, izq, der);
    }

    // '-expr' o '!expr'
    @Override
    public NodoAST visitExprUnaria(YParser.ExprUnariaContext ctx) {
        String operador;
        if (ctx.MENOS() != null) {
            operador = "-";
        } else if (ctx.NOT() != null) {
            operador = "!";
        } else {
            return null;
        }

        NodoExprComun operando = (NodoExprComun) visit(ctx.expresion());
        if (operando == null) {
            return null;
        }
        return new Unaria(linea(ctx), columna(ctx), operador, operando, true);
    }

    // 'nombre(args)'  ->  NodoExpr.LlamadaFuncion
    @Override
    public NodoAST visitExprLlamadaFuncion(YParser.ExprLlamadaFuncionContext ctx) {
        if (ctx.ID() == null) {
            return null;
        }
        List<NodoExprComun> argumentos = new ArrayList<>();
        if (ctx.argumentos() != null) {
            for (YParser.ExpresionContext e : ctx.argumentos().expresion()) {
                NodoAST nodo = visit(e);
                if (nodo instanceof NodoExprComun) {
                    argumentos.add((NodoExprComun) nodo);
                }
            }
        }
        return new LlamadaFuncion(linea(ctx), columna(ctx), ctx.ID().getText(), argumentos);
    }

    @Override
    public NodoAST visitArgumentos(YParser.ArgumentosContext ctx) {
        return null;
    }

    // 'si/sino.../contrario'  ->  NodoSentencia.Condicional.
    @Override
    public NodoAST visitCondicional(YParser.CondicionalContext ctx) {
        NodoExprComun condicionSi = (NodoExprComun) visit(ctx.expresion());
        List<NodoSentenciaComun> cuerpoSi = construirBloque(ctx.bloque(0));

        // Cada 'sino' es una rama; ahora puede haber varias.
        List<RamaSino> ramas = new ArrayList<>();
        for (YParser.RamaSinoContext r : ctx.ramaSino()) {
            NodoExprComun condicionSino = (NodoExprComun) visit(r.expresion());
            List<NodoSentenciaComun> cuerpoSino = construirBloque(r.bloque());
            ramas.add(new RamaSino(linea(r), columna(r), condicionSino, cuerpoSino));
        }

        // 'contrario' opcional: es el segundo bloque directo de la regla
        // (los bloques de los 'sino' viven dentro de ramaSino).
        List<NodoSentenciaComun> cuerpoContrario = null;
        if (ctx.CONTRARIO() != null) {
            cuerpoContrario = construirBloque(ctx.bloque(1));
        }

        return new Condicional(linea(ctx), columna(ctx),
                condicionSi, cuerpoSi, ramas, cuerpoContrario);
    }

    // 'elegir (expr): caso ... siempre ...'  ->  NodoSentencia.Elegir
    @Override
    public NodoAST visitElegir(YParser.ElegirContext ctx) {
        NodoExprComun expresion = (NodoExprComun) visit(ctx.expresion());

        List<CasoElegir> casos = new ArrayList<>();
        for (YParser.CasoContext c : ctx.caso()) {
            NodoAST nodo = visit(c);
            if (nodo instanceof CasoElegir) {
                casos.add((CasoElegir) nodo);
            }
        }

        SiempreElegir siempre = null;
        if (ctx.siempre() != null) {
            NodoAST nodo = visit(ctx.siempre());
            if (nodo instanceof SiempreElegir) {
                siempre = (SiempreElegir) nodo;
            }
        }

        return new Elegir(linea(ctx), columna(ctx), expresion, casos, siempre);
    }

    // 'caso N: ...'  ->  NodoSentencia.CasoElegir
    @Override
    public NodoAST visitCaso(YParser.CasoContext ctx) {
        NodoExprComun valor = (NodoExprComun) visit(ctx.literal());
        if (valor == null) {
            return null;
        }
        List<NodoSentenciaComun> cuerpo = construirBloque(ctx.bloque());
        return new CasoElegir(linea(ctx), columna(ctx), valor, cuerpo);
    }

    // 'siempre: ...'  ->  NodoSentencia.SiempreElegir.
    @Override
    public NodoAST visitSiempre(YParser.SiempreContext ctx) {
        List<NodoSentenciaComun> cuerpo = construirBloque(ctx.bloque());
        return new SiempreElegir(linea(ctx), columna(ctx), cuerpo);
    }

    // 'para (init; cond; act): ...'  ->  NodoSentencia.CicloPara
    @Override
    public NodoAST visitCicloPara(YParser.CicloParaContext ctx) {
        String tipo = normalizarTipo(ctx.inicializacionPara().tipo().getText());
        String nombre = ctx.inicializacionPara().ID().getText();
        NodoExprComun valorInicial = (NodoExprComun) visit(ctx.inicializacionPara().expresion());

        NodoExprComun condicion = (NodoExprComun) visit(ctx.condicionPara().expresion());

        String operadorActualizacion = ctx.actualizacionPara().INCREMENTO() != null ? "++" : "--";

        List<NodoSentenciaComun> cuerpo = construirBloque(ctx.bloque());

        return new CicloPara(linea(ctx), columna(ctx), tipo, nombre, valorInicial, condicion, operadorActualizacion, cuerpo);
    }

    @Override
    public NodoAST visitInicializacionPara(YParser.InicializacionParaContext ctx) {
        return null;
    }

    @Override
    public NodoAST visitCondicionPara(YParser.CondicionParaContext ctx) {
        return null;
    }

    @Override
    public NodoAST visitActualizacionPara(YParser.ActualizacionParaContext ctx) {
        return null;
    }

    // 'mientras (cond) hacer ...'  ->  NodoSentencia.CicloMientras.
    @Override
    public NodoAST visitCicloMientras(YParser.CicloMientrasContext ctx) {
        NodoExprComun condicion = (NodoExprComun) visit(ctx.expresion());
        List<NodoSentenciaComun> cuerpo = construirBloque(ctx.bloque());
        return new CicloMientras(linea(ctx), columna(ctx), condicion, cuerpo);
    }

    // 'hacer: ... mientras (cond)'  ->  NodoSentencia.CicloHacerMientras.
    @Override
    public NodoAST visitCicloHacerMientras(YParser.CicloHacerMientrasContext ctx) {
        List<NodoSentenciaComun> cuerpo = construirBloque(ctx.bloque());
        NodoExprComun condicion = (NodoExprComun) visit(ctx.expresion());
        return new CicloHacerMientras(linea(ctx), columna(ctx), cuerpo, condicion);
    }

    protected int linea(org.antlr.v4.runtime.ParserRuleContext ctx) {
        return ctx.getStart().getLine();
    }

    protected int columna(org.antlr.v4.runtime.ParserRuleContext ctx) {
        return ctx.getStart().getCharPositionInLine();
    }

    protected String normalizarTipo(String texto) {
        return texto;
    }
}
