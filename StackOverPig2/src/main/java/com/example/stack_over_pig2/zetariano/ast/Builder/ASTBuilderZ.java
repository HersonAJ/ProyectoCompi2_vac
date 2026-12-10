package com.example.stack_over_pig2.zetariano.ast.Builder;

import com.example.stack_over_pig2.zetariano.ast.nodos.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.expr.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.*;
import com.example.zetariano.analizador.gramatica.ZParser;
import com.example.zetariano.analizador.gramatica.ZParserBaseVisitor;
import com.example.zetariano.analizador.gramatica.ZParserVisitor;
import org.antlr.v4.runtime.tree.AbstractParseTreeVisitor;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

public class ASTBuilderZ extends ZParserBaseVisitor<NodoASTz> {

    // PROGRAMA Y CLASE
    /** package a.b; import x.y;  class   -> NodoProgramaZ con paquetes, imports y clase**/
    @Override
    public NodoASTz visitPrograma(ZParser.ProgramaContext ctx) {

        String paquete = ctx.paquete() != null
                ? ctx.paquete().nombreImportacion().getText()
                : null;

        List<NodoImportacionZ> importaciones = new ArrayList<>();
        for (ZParser.ImportacionContext i : ctx.importacion()) {
            NodoASTz nodo = visit(i);
            if (nodo instanceof NodoImportacionZ imp) importaciones.add(imp);
        }

        NodoClaseZ clase = (NodoClaseZ) visit(ctx.claseDefinicion());
        return new NodoProgramaZ(linea(ctx), columna(ctx), paquete, importaciones, clase);
    }

    @Override
    public NodoASTz visitPaquete(ZParser.PaqueteContext ctx) {
        return null;
    }

    /** import a.b.c o import a.b.*;  -> NodoImporacionZ**/
    @Override
    public NodoASTz visitImportacion(ZParser.ImportacionContext ctx) {
        String nombre = ctx.nombreImportacion().getText();
        boolean comodin = ctx.POR() != null;
        return new NodoImportacionZ(linea(ctx), columna(ctx), nombre, comodin);
    }


    @Override
    public NodoASTz visitNombreImportacion(ZParser.NombreImportacionContext ctx) {
        return null;
    }

    /** '[public] class X [extends Y] { ... }'  ->  NodoClase con atributos, constructores y métodos. */
    @Override
    public NodoASTz visitClaseDefinicion(ZParser.ClaseDefinicionContext ctx) {
        String nombre = ctx.ID().getText();
        // sin 'extends' la superclase es null
        String superclase = ctx.herencia() != null ? ctx.herencia().ID().getText() : null;
        // una clase solo puede ser public o de paquete (sin modificador)
        Visibilidad visibilidad = ctx.PUBLIC() != null ? Visibilidad.PUBLICO : Visibilidad.PAQUETE;

        List<NodoAtributoZ> atributos = new ArrayList<>();
        List<NodoConstructor> constructores = new ArrayList<>();
        List<NodoMetodo> metodos = new ArrayList<>();

        for (ZParser.MiembroClaseContext m : ctx.miembroClase()) {
            NodoASTz nodo = visit(m);
            if (nodo instanceof NodoAtributoZ a) atributos.add(a);
            else if (nodo instanceof NodoConstructor c) constructores.add(c);
            else if (nodo instanceof NodoMetodo me) metodos.add(me);
        }

        return new NodoClaseZ(linea(ctx), columna(ctx), visibilidad, nombre, superclase,
                atributos, constructores, metodos);
    }

    @Override
    public NodoASTz visitHerencia(ZParser.HerenciaContext ctx) { return null; }

    @Override
    public NodoASTz visitMiembroClase(ZParser.MiembroClaseContext ctx) {
        return visit(ctx.getChild(0));
    }

    @Override
    public NodoASTz visitModificador(ZParser.ModificadorContext ctx) { return null;}

    /** '[modificador] tipo ID;'  ->  NodoAtributoZ con visibilidad, tipo y dimensiones. */
    @Override
    public NodoASTz visitAtributo(ZParser.AtributoContext ctx) {
        Visibilidad visibilidad = visibilidadDe(ctx.modificador());
        String tipo = ctx.tipo().getText();
        String nombre = ctx.ID().getText();
        int dimensiones = ctx.COR_IZQ().size();
        return new NodoAtributoZ(linea(ctx), columna(ctx), visibilidad, tipo, nombre, dimensiones);
    }

    /** '[modificador] Nombre(params) { ... }'  ->  NodoConstructor. */
    @Override
    public NodoASTz visitConstructor(ZParser.ConstructorContext ctx) {
        Visibilidad visibilidad = visibilidadDe(ctx.modificador());
        String nombre = ctx.ID().getText();
        List<NodoParametroZ> parametros = construirParametros(ctx.parametros());
        List<NodoSentenciaZ> cuerpo = construirBloque(ctx.bloque());
        return new NodoConstructor(linea(ctx), columna(ctx), visibilidad, nombre, parametros, cuerpo);
    }

    /** '[@Override] [modificador] tipo nombre(params) { ... }'  ->  NodoMetodo. */
    @Override
    public NodoASTz visitMetodo(ZParser.MetodoContext ctx) {
        boolean esOverride = ctx.OVERRIDE() != null;
        Visibilidad visibilidad = visibilidadDe(ctx.modificador());
        String nombre = ctx.ID().getText();
        String tipoRetorno = ctx.VOID() != null ? null : ctx.tipo().getText();
        List<NodoParametroZ> parametros = construirParametros(ctx.parametros());
        List<NodoSentenciaZ> cuerpo = construirBloque(ctx.bloque());
        return new NodoMetodo(linea(ctx), columna(ctx), esOverride, visibilidad, nombre,
                parametros, tipoRetorno, cuerpo);
    }

    @Override
    public NodoASTz visitParametros(ZParser.ParametrosContext ctx) {
        return null;
    }


    /** 'tipo ID'  ->  NodoParametroZ. */
    @Override
    public NodoASTz visitParametro(ZParser.ParametroContext ctx) {
        return new NodoParametroZ(linea(ctx), columna(ctx), ctx.tipo().getText(), ctx.ID().getText());
    }

    @Override
    public NodoASTz visitTipo(ZParser.TipoContext ctx) { return null;}


    @Override
    public NodoASTz visitBloque(ZParser.BloqueContext ctx) { return null; }


    @Override
    public NodoASTz visitSentencia(ZParser.SentenciaContext ctx) { return visit(ctx.getChild(0)); }


    // DECLARACION Y ASIGNACION
    /** 'tipoDeclaracion ID ( = init)?;'  ->  NodoSentencia.DeclaracionVariable. */
    @Override
    public NodoASTz visitDeclaracion(ZParser.DeclaracionContext ctx) {
        String tipo = ctx.tipoDeclaracion().tipo().getText();
        int dimensiones = ctx.tipoDeclaracion().COR_IZQ().size();
        String nombre = ctx.ID().getText();
        NodoExprZ inicializacion = ctx.inicializador() != null ? (NodoExprZ) visit(ctx.inicializador()) : null;
        return new DeclaracionVariableZ(linea(ctx), columna(ctx), tipo, nombre, dimensiones, inicializacion);
    }

    @Override
    public NodoASTz visitTipoDeclaracion(ZParser.TipoDeclaracionContext ctx) { return null; }


    /** '{ e1, e2, ... }'  ->  NodoExpr.ListaLiteral;  resto  ->  expresión normal. */
    @Override
    public NodoASTz visitInicializador(ZParser.InicializadorContext ctx) {
        //forma '{ expr, expr, ... }' -> literal de lista (arreglos)
        if (ctx.LLAVE_IZQ() != null) {
            List<NodoExprZ> elementos = new ArrayList<>();
            if (ctx.listaExpresiones() != null) {
                for (ZParser.ExpresionContext e : ctx.listaExpresiones().expresion()) {
                    NodoASTz nodo = visit(e);
                    if (nodo instanceof NodoExprZ expr) elementos.add(expr);
                }
            }
            return new ListaLiteralZ(linea(ctx), columna(ctx), elementos);
        }
        //forma normal: cualquier expresion ('new Persona(...)', 'new int[5]', literal, etc.)
        return visit(ctx.expresion());
    }

    @Override
    public NodoASTz visitListaExpresiones(ZParser.ListaExpresionesContext ctx) { return null; }


    /** 'destino op valor;'  ->  NodoSentencia.Asignacion (op: =, +=, -=, *=). */
    @Override
    public NodoASTz visitAsignacion(ZParser.AsignacionContext ctx) {
        NodoExprZ destino = (NodoExprZ) visit(ctx.expresion(0));
        String operador = ctx.getChild(1).getText(); // '=', '+=', '-=' o '*='
        NodoExprZ valor = (NodoExprZ) visit(ctx.expresion(1));
        return new AsignacionZ(linea(ctx), columna(ctx), operador, destino, valor);
    }

    /** Expresión suelta como sentencia  ->  NodoSentencia.ExpresionComoSentencia. */
    @Override
    public NodoASTz visitExpresionSentencia(ZParser.ExpresionSentenciaContext ctx) {
        NodoExprZ expr = (NodoExprZ) visit(ctx.expresion());
        return new ExpresionComoSentenciaZ(linea(ctx), columna(ctx), expr);
    }

    // CONDICIONAL Y SWITCH
    /** 'if (c) ... else ...'  ->  NodoSentencia.Condicional. */
    @Override
    public NodoASTz visitCondicional(ZParser.CondicionalContext ctx) {
        NodoExprZ condicion = (NodoExprZ) visit(ctx.expresion());
        List<NodoSentenciaZ> cuerpoSi = construirCuerpo(ctx.sentenciaOBloque(0));
        List<NodoSentenciaZ> cuerpoSino = ctx.ELSE() != null
                ? construirCuerpo(ctx.sentenciaOBloque(1))
                : null;
        return new CondicionalZ(linea(ctx), columna(ctx), condicion, cuerpoSi, cuerpoSino);
    }

    @Override
    public NodoASTz visitSentenciaOBloque(ZParser.SentenciaOBloqueContext ctx) {
        return null;
    }

    /** 'switch (expr) { case ... default ... }'  ->  NodoSentencia.Switch. */
    @Override
    public NodoASTz visitSwitchSentencia(ZParser.SwitchSentenciaContext ctx) {
        NodoExprZ expresion = (NodoExprZ) visit(ctx.expresion());

        List<CasoSwitchZ> casos = new ArrayList<>();
        for (ZParser.CasoSwitchContext c : ctx.casoSwitch()) {
            NodoASTz nodo = visit(c);
            if (nodo instanceof CasoSwitchZ caso) casos.add(caso);
        }

        CasoDefaultZ casoDefault = null;
        if (ctx.casoDefault() != null) {
            NodoASTz nodo = visit(ctx.casoDefault());
            if (nodo instanceof CasoDefaultZ cd) casoDefault = cd;
        }

        return new SwitchZ(linea(ctx), columna(ctx), expresion, casos, casoDefault);
    }

    /** 'case valor: ...'  ->  NodoSentencia.CasoSwitch. */
    @Override
    public NodoASTz visitCasoSwitch(ZParser.CasoSwitchContext ctx) {
        NodoExprZ valor = (NodoExprZ) visit(ctx.literal());
        List<NodoSentenciaZ> cuerpo = new ArrayList<>();
        for (ZParser.SentenciaContext s : ctx.sentencia()) {
            NodoASTz nodo = visit(s);
            if (nodo instanceof NodoSentenciaZ sentencia) cuerpo.add(sentencia);
        }
        return new CasoSwitchZ(linea(ctx), columna(ctx), valor, cuerpo);
    }

    /** 'default: ...'  ->  NodoSentencia.CasoDefault. */
    @Override
    public NodoASTz visitCasoDefault(ZParser.CasoDefaultContext ctx) {
        List<NodoSentenciaZ> cuerpo = new ArrayList<>();
        for (ZParser.SentenciaContext s : ctx.sentencia()) {
            NodoASTz nodo = visit(s);
            if (nodo instanceof NodoSentenciaZ sentencia) cuerpo.add(sentencia);
        }
        return new CasoDefaultZ(linea(ctx), columna(ctx), cuerpo);
    }

    // CICLOS
    /** 'for (init; cond; act) { ... }'  ->  NodoSentencia.CicloPara. */
    @Override
    public NodoASTz visitCicloFor(ZParser.CicloForContext ctx) {
        NodoSentenciaZ inicializacion = ctx.forInit() != null ? (NodoSentenciaZ) visit(ctx.forInit()) : null;
        NodoExprZ condicion = ctx.expresion() != null ? (NodoExprZ) visit(ctx.expresion()) : null;
        NodoSentenciaZ actualizacion = ctx.forActualizacion() != null ? (NodoSentenciaZ) visit(ctx.forActualizacion()) : null;
        List<NodoSentenciaZ> cuerpo = construirCuerpo(ctx.sentenciaOBloque());
        return new CicloParaZ(linea(ctx), columna(ctx), inicializacion, condicion, actualizacion, cuerpo);
    }

    /** 'tipo ID = expr'  ->  DeclaracionVariable;  'expr'  ->  ExpresionComoSentencia. */
    @Override
    public NodoASTz visitForInit(ZParser.ForInitContext ctx) {
        //alternativa 1: 'tipo ID = expresion' -> se modela como declaracion
        if (ctx.tipo() != null) {
            String tipo = ctx.tipo().getText();
            String nombre = ctx.ID().getText();
            NodoExprZ valor = (NodoExprZ) visit(ctx.expresion());
            return new DeclaracionVariableZ(linea(ctx), columna(ctx), tipo, nombre, 0, valor);
        }
        //alternativa 2: solo una expresion
        NodoExprZ expr = (NodoExprZ) visit(ctx.expresion());
        return new ExpresionComoSentenciaZ(linea(ctx), columna(ctx), expr);
    }

    /** 'expr ++/--'  ->  ExpresionComoSentencia con IncrementoDecremento;  resto  ->  expresión. */
    @Override
    public NodoASTz visitForActualizacion(ZParser.ForActualizacionContext ctx) {
        NodoExprZ base = (NodoExprZ) visit(ctx.expresion());
        if (ctx.INCREMENTO() != null || ctx.DECREMENTO() != null) {
            String operador = ctx.INCREMENTO() != null ? "++" : "--";
            NodoExprZ incremento = new IncrementoDecrementoZ(linea(ctx), columna(ctx), operador, base, false);
            return new ExpresionComoSentenciaZ(linea(ctx), columna(ctx), incremento);
        }
        return new ExpresionComoSentenciaZ(linea(ctx), columna(ctx), base);
    }

    /** 'while (cond) { ... }'  ->  NodoSentencia.CicloMientras. */
    @Override
    public NodoASTz visitCicloWhile(ZParser.CicloWhileContext ctx) {
        NodoExprZ condicion = (NodoExprZ) visit(ctx.expresion());
        List<NodoSentenciaZ> cuerpo = construirCuerpo(ctx.sentenciaOBloque());
        return new CicloMientrasZ(linea(ctx), columna(ctx), condicion, cuerpo);
    }

    /** 'do { ... } while (cond);'  ->  NodoSentencia.CicloHacerMientras. */
    @Override
    public NodoASTz visitCicloDoWhile(ZParser.CicloDoWhileContext ctx) {
        List<NodoSentenciaZ> cuerpo = construirBloque(ctx.bloque());
        NodoExprZ condicion = (NodoExprZ) visit(ctx.expresion());
        return new CicloHacerMientrasZ(linea(ctx), columna(ctx), cuerpo, condicion);
    }

    // RETORNO
    /** 'return expr?;'  ->  NodoSentencia.Retorno. */
    @Override
    public NodoASTz visitRetorno(ZParser.RetornoContext ctx) {
        NodoExprZ valor = ctx.expresion() != null ? (NodoExprZ) visit(ctx.expresion()) : null;
        return new RetornoZ(linea(ctx), columna(ctx), valor);
    }

    /** 'println(expr);'  /  'print(expr);'  ->  NodoSentencia.Imprimir. */
    @Override
    public NodoASTz visitImprimir(ZParser.ImprimirContext ctx) {
        boolean saltoDeLinea = ctx.PRINTLN() != null;
        NodoExprZ expresion = (NodoExprZ) visit(ctx.expresion());
        return new ImprimirZ(linea(ctx), columna(ctx), saltoDeLinea, expresion);
    }

    /** 'readln();'  ->  NodoSentencia.Leer. */
    @Override
    public NodoASTz visitLeer(ZParser.LeerContext ctx) { return new LeerZ(linea(ctx), columna(ctx)); }


    /** 'break;'  ->  NodoSentencia.Romper. */
    @Override
    public NodoASTz visitRomper(ZParser.RomperContext ctx) { return new RomperZ(linea(ctx), columna(ctx)); }


    /** 'continue;'  ->  NodoSentencia.Continuar. */
    @Override
    public NodoASTz visitContinuar(ZParser.ContinuarContext ctx) { return new ContinuarZ(linea(ctx), columna(ctx)); }


    //metodos para la herencia
    @Override
    public NodoASTz visitLlamadaSuperConstructor(ZParser.LlamadaSuperConstructorContext ctx) {
        List<NodoExprZ> argumentos = construirArgumentos(ctx.argumentos());
        return new LlamadaSuperConstructorZ(linea(ctx), columna(ctx), argumentos);
    }

    /** 'objeto.nombre(args)'  ->  NodoExpr.LlamadaMetodo. */
    @Override
    public NodoASTz visitExprLlamadaMetodo(ZParser.ExprLlamadaMetodoContext ctx) {
        NodoExprZ objeto = (NodoExprZ) visit(ctx.expresion());
        String nombre = ctx.ID().getText();
        List<NodoExprZ> argumentos = construirArgumentos(ctx.argumentos());
        return new LlamadaMetodoZ(linea(ctx), columna(ctx), objeto, nombre, argumentos);
    }

    /** 'a < b', 'a > b', 'a <= b' o 'a >= b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTz visitExprRelacional(ZParser.ExprRelacionalContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    /** 'a == b' o 'a != b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTz visitExprIgualdad(ZParser.ExprIgualdadContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    /** Identificador como expresión  ->  NodoExpr.Identificador. */
    @Override
    public NodoASTz visitExprIdentificador(ZParser.ExprIdentificadorContext ctx) {
        return new IdentificadorZ(linea(ctx), columna(ctx), ctx.ID().getText());
    }

    // ACCESOS Y LLAMADAS
    /** 'objeto.atributo'  ->  NodoExpr.AccesoAtributo. */
    @Override
    public NodoASTz visitExprAccesoAtributo(ZParser.ExprAccesoAtributoContext ctx) {
        NodoExprZ objeto = (NodoExprZ) visit(ctx.expresion());
        return new AccesoAtributoZ(linea(ctx), columna(ctx), objeto, ctx.ID().getText());
    }

    /** 'new Clase(args)'  ->  NodoExpr.InstanciaObjeto. */
    @Override
    public NodoASTz visitExprInstanciacionObjeto(ZParser.ExprInstanciacionObjetoContext ctx) {
        String tipoClase = ctx.ID().getText();
        List<NodoExprZ> argumentos = construirArgumentos(ctx.argumentos());
        return new InstanciaObjetoZ(linea(ctx), columna(ctx), tipoClase, argumentos);
    }

    /** '-expr' o '!expr'  ->  NodoExpr.Unaria. */
    @Override
    public NodoASTz visitExprUnaria(ZParser.ExprUnariaContext ctx) {
        String operador = ctx.MENOS() != null ? "-" : "!";
        NodoExprZ operando = (NodoExprZ) visit(ctx.expresion());
        return new UnariaZ(linea(ctx), columna(ctx), operador, operando);
    }

    @Override
    public NodoASTz visitExprLlamadaMetodoSuper(ZParser.ExprLlamadaMetodoSuperContext ctx) {
        String nombre = ctx.ID().getText();
        List<NodoExprZ> argumentos = construirArgumentos(ctx.argumentos());
        return new LlamadaMetodoSuperZ(linea(ctx), columna(ctx), nombre, argumentos);
    }

    /** 'cond ? a : b'  ->  NodoExpr.Ternaria. */
    @Override
    public NodoASTz visitExprTernaria(ZParser.ExprTernariaContext ctx) {
        NodoExprZ condicion = (NodoExprZ) visit(ctx.expresion(0));
        NodoExprZ siVerdadero = (NodoExprZ) visit(ctx.expresion(1));
        NodoExprZ siFalso = (NodoExprZ) visit(ctx.expresion(2));
        return new TernariaZ(linea(ctx), columna(ctx), condicion, siVerdadero, siFalso);
    }

    /** 'arreglo[indice]'  ->  NodoExpr.AccesoArray. */
    @Override
    public NodoASTz visitExprAccesoArray(ZParser.ExprAccesoArrayContext ctx) {
        NodoExprZ arreglo = (NodoExprZ) visit(ctx.expresion(0));
        NodoExprZ indice = (NodoExprZ) visit(ctx.expresion(1));
        return new AccesoArrayZ(linea(ctx), columna(ctx), arreglo, indice);
    }

    /** 'a + b' o 'a - b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTz visitExprSumaResta(ZParser.ExprSumaRestaContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    /** 'a && b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTz visitExprAnd(ZParser.ExprAndContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), "&&");
    }

    // EXPRESIONES BASICAS
    /** '(expr)'  ->  devuelve la expresión interna. */
    @Override
    public NodoASTz visitExprParentesis(ZParser.ExprParentesisContext ctx) { return visit(ctx.expresion()); }


    /** 'a || b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTz visitExprOr(ZParser.ExprOrContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), "||");
    }

    /** 'nombre(args)'  ->  NodoExpr.LlamadaFuncion. */
    @Override
    public NodoASTz visitExprLlamadaFuncion(ZParser.ExprLlamadaFuncionContext ctx) {
        String nombre = ctx.ID().getText();
        List<NodoExprZ> argumentos = construirArgumentos(ctx.argumentos());
        return new LlamadaFuncionZ(linea(ctx), columna(ctx), nombre, argumentos);
    }

    // OPERACIONES BINARIAS
    /** 'a * b', 'a / b' o 'a % b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTz visitExprMultiplicacion(ZParser.ExprMultiplicacionContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    /** Literal como expresión. */
    @Override
    public NodoASTz visitExprLiteral(ZParser.ExprLiteralContext ctx) { return visit(ctx.literal()); }


    /** 'this'  ->  NodoExpr.ObjetoActual. */
    @Override
    public NodoASTz visitExprThis(ZParser.ExprThisContext ctx) {
        return new ObjetoActualZ(linea(ctx), columna(ctx));
    }

    /** '++/-- expr'  ->  NodoExpr.IncrementoDecremento (prefijo). */
    @Override
    public NodoASTz visitExprPreIncrementoDecremento(ZParser.ExprPreIncrementoDecrementoContext ctx) {
        NodoExprZ operando = (NodoExprZ) visit(ctx.expresion());
        String operador = ctx.INCREMENTO() != null ? "++" : "--";
        return new IncrementoDecrementoZ(linea(ctx), columna(ctx), operador, operando, true);
    }

    // INCREMENTO/DECREMENTO Y OPERACIONES UNARIAS
    /** 'expr ++/--'  ->  NodoExpr.IncrementoDecremento (postfijo). */
    @Override
    public NodoASTz visitExprPostIncrementoDecremento(ZParser.ExprPostIncrementoDecrementoContext ctx) {
        NodoExprZ operando = (NodoExprZ) visit(ctx.expresion());
        String operador = ctx.INCREMENTO() != null ? "++" : "--";
        return new IncrementoDecrementoZ(linea(ctx), columna(ctx), operador, operando, false);
    }

    /** 'new tipo[d1][d2]...'  ->  NodoExpr.ArregloNuevo (dimensiones pueden ser null). */
    @Override
    public NodoASTz visitExprArregloNuevo(ZParser.ExprArregloNuevoContext ctx) {
        String tipoBase = ctx.tipo().getText();
        List<NodoExprZ> dimensiones = new ArrayList<>();

        //recorremos los hijos manualmente porque cada '[ ]' puede traer o no una expresion de tamano
        int totalHijos = ctx.getChildCount();
        for (int i = 0; i < totalHijos; i++) {
            ParseTree hijo = ctx.getChild(i);
            if (hijo instanceof ZParser.ExpresionContext expCtx) {
                dimensiones.add((NodoExprZ) visit(expCtx));
            } else if (hijo instanceof TerminalNode tn && tn.getSymbol().getType() == ZParser.COR_IZQ) {
                ParseTree siguiente = ctx.getChild(i + 1);
                if (siguiente instanceof TerminalNode tnSig && tnSig.getSymbol().getType() == ZParser.COR_DER) {
                    dimensiones.add(null); //corchete vacio
                }
            }
        }

        return new ArregloNuevoZ(linea(ctx), columna(ctx), tipoBase, dimensiones);
    }

    @Override
    public NodoASTz visitArgumentos(ZParser.ArgumentosContext ctx) { return null; }


    /** Literal: int, double, String, char, bool o null. */
    @Override
    public NodoASTz visitLiteral(ZParser.LiteralContext ctx) {
        if (ctx.ENTERO_LIT() != null) {
            return new LiteralEnteroZ(linea(ctx), columna(ctx), Integer.parseInt(ctx.ENTERO_LIT().getText()));
        }
        if (ctx.DECIMAL_LIT() != null) {
            return new LiteralDecimalZ(linea(ctx), columna(ctx), Double.parseDouble(ctx.DECIMAL_LIT().getText()));
        }
        if (ctx.CADENA_LIT() != null) {
            String texto = ctx.CADENA_LIT().getText();
            return new LiteralCadenaZ(linea(ctx), columna(ctx), texto.substring(1, texto.length() - 1));
        }
        if (ctx.CARACTER_LIT() != null) {
            String texto = ctx.CARACTER_LIT().getText();
            return new LiteralCaracterZ(linea(ctx), columna(ctx), texto.charAt(1));
        }
        if (ctx.TRUE() != null) {
            return new LiteralBoolZ(linea(ctx), columna(ctx), true);
        }
        if (ctx.FALSE() != null) {
            return new LiteralBoolZ(linea(ctx), columna(ctx), false);
        }
        return new LiteralNuloZ(linea(ctx), columna(ctx));
    }


    // HELPERS

    /** Convierte 'sentenciaOBloque' (con o sin llaves) a una lista uniforme. */
    private List<NodoSentenciaZ> construirCuerpo(ZParser.SentenciaOBloqueContext ctx) {
        if (ctx.bloque() != null) {
            return construirBloque(ctx.bloque());
        }
        NodoASTz nodo = visit(ctx.sentencia());
        List<NodoSentenciaZ> cuerpo = new ArrayList<>();
        if (nodo instanceof NodoSentenciaZ sentencia) cuerpo.add(sentencia);
        return cuerpo;
    }

    /** Convierte las sentencias de un bloque en lista de nodos. */
    private List<NodoSentenciaZ> construirBloque(ZParser.BloqueContext ctx) {
        List<NodoSentenciaZ> cuerpo = new ArrayList<>();
        if (ctx == null) return cuerpo;
        for (ZParser.SentenciaContext s : ctx.sentencia()) {
            NodoASTz nodo = visit(s);
            if (nodo instanceof NodoSentenciaZ sentencia) cuerpo.add(sentencia);
        }
        return cuerpo;
    }

    /** Construye un NodoExpr.Binaria a partir de dos subexpresiones. */
    private NodoExprZ construirBinaria(org.antlr.v4.runtime.ParserRuleContext ctx,
                                      ZParser.ExpresionContext izqCtx,
                                      ZParser.ExpresionContext derCtx,
                                      String operador) {
        NodoExprZ izq = (NodoExprZ) visit(izqCtx);
        NodoExprZ der = (NodoExprZ) visit(derCtx);
        return new BinariaZ(linea(ctx), columna(ctx), operador, izq, der);
    }

    /** Convierte los argumentos del parser en lista de expresiones. */
    private List<NodoExprZ> construirArgumentos(ZParser.ArgumentosContext ctx) {
        List<NodoExprZ> argumentos = new ArrayList<>();
        if (ctx == null) return argumentos;
        for (ZParser.ExpresionContext e : ctx.expresion()) {
            NodoASTz nodo = visit(e);
            if (nodo instanceof NodoExprZ expr) argumentos.add(expr);
        }
        return argumentos;
    }

    /** Sin modificador el miembro es de paquete ('default'); si viene, public/private/protected. */
    private Visibilidad visibilidadDe(ZParser.ModificadorContext ctx) {
        if (ctx == null) return Visibilidad.PAQUETE;
        if (ctx.PUBLIC() != null) return Visibilidad.PUBLICO;
        if (ctx.PRIVATE() != null) return Visibilidad.PRIVADO;
        return Visibilidad.PROTEGIDO;
    }

    /** Convierte los parámetros del parser en nodos NodoParametroZ. */
    private List<NodoParametroZ> construirParametros(ZParser.ParametrosContext ctx) {
        List<NodoParametroZ> parametros = new ArrayList<>();
        if (ctx == null) return parametros;
        for (ZParser.ParametroContext p : ctx.parametro()) {
            NodoASTz nodo = visit(p);
            if (nodo instanceof NodoParametroZ param) parametros.add(param);
        }
        return parametros;
    }

    private int linea(org.antlr.v4.runtime.ParserRuleContext ctx) { return ctx.getStart().getLine(); }

    private int columna(org.antlr.v4.runtime.ParserRuleContext ctx) { return ctx.getStart().getCharPositionInLine(); }
}
