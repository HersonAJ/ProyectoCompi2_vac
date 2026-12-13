package com.example.stack_over_pig2.zetariano.ast.Builder;

import com.example.stack_over_pig2.comun.NodoAST;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.comun.sentencias.CicloHacerMientras;
import com.example.stack_over_pig2.comun.sentencias.CicloMientras;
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

public class ASTBuilderZ extends ZParserBaseVisitor<NodoAST> {

    // PROGRAMA Y CLASE
    /** package a.b; import x.y;  class   -> NodoProgramaZ con paquetes, imports y clase**/
    @Override
    public NodoAST visitPrograma(ZParser.ProgramaContext ctx) {

        String paquete = ctx.paquete() != null
                ? ctx.paquete().nombreImportacion().getText()
                : null;

        List<NodoImportacionZ> importaciones = new ArrayList<>();
        for (ZParser.ImportacionContext i : ctx.importacion()) {
            NodoAST nodo = visit(i);
            if (nodo instanceof NodoImportacionZ imp) importaciones.add(imp);
        }

        NodoClaseZ clase = (NodoClaseZ) visit(ctx.claseDefinicion());
        return new NodoProgramaZ(linea(ctx), columna(ctx), paquete, importaciones, clase);
    }

    @Override
    public NodoAST visitPaquete(ZParser.PaqueteContext ctx) {
        return null;
    }

    /** import a.b.c o import a.b.*;  -> NodoImporacionZ**/
    @Override
    public NodoAST visitImportacion(ZParser.ImportacionContext ctx) {
        String nombre = ctx.nombreImportacion().getText();
        boolean comodin = ctx.POR() != null;
        return new NodoImportacionZ(linea(ctx), columna(ctx), nombre, comodin);
    }


    @Override
    public NodoAST visitNombreImportacion(ZParser.NombreImportacionContext ctx) {
        return null;
    }

    /** '[public] class X [extends Y] { ... }'  ->  NodoClase con atributos, constructores y métodos. */
    @Override
    public NodoAST visitClaseDefinicion(ZParser.ClaseDefinicionContext ctx) {
        String nombre = ctx.ID().getText();
        // sin 'extends' la superclase es null
        String superclase = ctx.herencia() != null ? ctx.herencia().ID().getText() : null;
        // una clase solo puede ser public o de paquete (sin modificador)
        Visibilidad visibilidad = ctx.PUBLIC() != null ? Visibilidad.PUBLICO : Visibilidad.PAQUETE;

        List<NodoAtributoZ> atributos = new ArrayList<>();
        List<NodoConstructor> constructores = new ArrayList<>();
        List<NodoMetodo> metodos = new ArrayList<>();

        for (ZParser.MiembroClaseContext m : ctx.miembroClase()) {
            NodoAST nodo = visit(m);
            if (nodo instanceof NodoAtributoZ a) atributos.add(a);
            else if (nodo instanceof NodoConstructor c) constructores.add(c);
            else if (nodo instanceof NodoMetodo me) metodos.add(me);
        }

        return new NodoClaseZ(linea(ctx), columna(ctx), visibilidad, nombre, superclase,
                atributos, constructores, metodos);
    }

    @Override
    public NodoAST visitHerencia(ZParser.HerenciaContext ctx) { return null; }

    @Override
    public NodoAST visitMiembroClase(ZParser.MiembroClaseContext ctx) {
        return visit(ctx.getChild(0));
    }

    @Override
    public NodoAST visitModificador(ZParser.ModificadorContext ctx) { return null;}

    /** '[modificador] tipo ID;'  ->  NodoAtributoZ con visibilidad, tipo y dimensiones. */
    @Override
    public NodoAST visitAtributo(ZParser.AtributoContext ctx) {
        Visibilidad visibilidad = visibilidadDe(ctx.modificador());
        String tipo = ctx.tipo().getText();
        String nombre = ctx.ID().getText();
        int dimensiones = ctx.COR_IZQ().size();
        return new NodoAtributoZ(linea(ctx), columna(ctx), visibilidad, tipo, nombre, dimensiones);
    }

    /** '[modificador] Nombre(params) { ... }'  ->  NodoConstructor. */
    @Override
    public NodoAST visitConstructor(ZParser.ConstructorContext ctx) {
        Visibilidad visibilidad = visibilidadDe(ctx.modificador());
        String nombre = ctx.ID().getText();
        List<NodoParametroZ> parametros = construirParametros(ctx.parametros());
        List<NodoSentenciaComun> cuerpo = construirBloque(ctx.bloque());
        return new NodoConstructor(linea(ctx), columna(ctx), visibilidad, nombre, parametros, cuerpo);
    }

    /** '[@Override] [modificador] tipo nombre(params) { ... }'  ->  NodoMetodo. */
    @Override
    public NodoAST visitMetodo(ZParser.MetodoContext ctx) {
        boolean esOverride = ctx.OVERRIDE() != null;
        Visibilidad visibilidad = visibilidadDe(ctx.modificador());
        String nombre = ctx.ID().getText();
        String tipoRetorno = ctx.VOID() != null ? null : ctx.tipo().getText();
        List<NodoParametroZ> parametros = construirParametros(ctx.parametros());
        List<NodoSentenciaComun> cuerpo = construirBloque(ctx.bloque());
        return new NodoMetodo(linea(ctx), columna(ctx), esOverride, visibilidad, nombre,
                parametros, tipoRetorno, cuerpo);
    }

    @Override
    public NodoAST visitParametros(ZParser.ParametrosContext ctx) {
        return null;
    }


    /** 'tipo ID'  ->  NodoParametroZ. */
    @Override
    public NodoAST visitParametro(ZParser.ParametroContext ctx) {
        return new NodoParametroZ(linea(ctx), columna(ctx), ctx.tipo().getText(), ctx.ID().getText());
    }

    @Override
    public NodoAST visitTipo(ZParser.TipoContext ctx) { return null;}


    @Override
    public NodoAST visitBloque(ZParser.BloqueContext ctx) { return null; }


    @Override
    public NodoAST visitSentencia(ZParser.SentenciaContext ctx) { return visit(ctx.getChild(0)); }


    // DECLARACION Y ASIGNACION
    /** 'tipoDeclaracion ID ( = init)?;'  ->  NodoSentencia.DeclaracionVariable. */
    @Override
    public NodoAST visitDeclaracion(ZParser.DeclaracionContext ctx) {
        String tipo = ctx.tipoDeclaracion().tipo().getText();
        int dimensiones = ctx.tipoDeclaracion().COR_IZQ().size();
        String nombre = ctx.ID().getText();
        NodoExprComun inicializacion = ctx.inicializador() != null ? (NodoExprComun) visit(ctx.inicializador()) : null;
        return new DeclaracionVariableZ(linea(ctx), columna(ctx), tipo, nombre, dimensiones, inicializacion);
    }

    @Override
    public NodoAST visitTipoDeclaracion(ZParser.TipoDeclaracionContext ctx) { return null; }


    /** '{ e1, e2, ... }'  ->  NodoExpr.ListaLiteral;  resto  ->  expresión normal. */
    @Override
    public NodoAST visitInicializador(ZParser.InicializadorContext ctx) {
        //forma '{ expr, expr, ... }' -> literal de lista (arreglos)
        if (ctx.LLAVE_IZQ() != null) {
            List<NodoExprComun> elementos = new ArrayList<>();
            if (ctx.listaExpresiones() != null) {
                for (ZParser.ExpresionContext e : ctx.listaExpresiones().expresion()) {
                    NodoAST nodo = visit(e);
                    if (nodo instanceof NodoExprComun expr) elementos.add(expr);
                }
            }
            return new ListaLiteralZ(linea(ctx), columna(ctx), elementos);
        }
        //forma normal: cualquier expresion ('new Persona(...)', 'new int[5]', literal, etc.)
        return visit(ctx.expresion());
    }

    @Override
    public NodoAST visitListaExpresiones(ZParser.ListaExpresionesContext ctx) { return null; }


    /** 'destino op valor;'  ->  NodoSentencia.Asignacion (op: =, +=, -=, *=). */
    @Override
    public NodoAST visitAsignacion(ZParser.AsignacionContext ctx) {
        NodoExprComun destino = (NodoExprComun) visit(ctx.expresion(0));
        String operador = ctx.getChild(1).getText(); // '=', '+=', '-=' o '*='
        NodoExprComun valor = (NodoExprComun) visit(ctx.expresion(1));
        return new AsignacionZ(linea(ctx), columna(ctx), operador, destino, valor);
    }

    /** Expresión suelta como sentencia  ->  NodoSentencia.ExpresionComoSentencia. */
    @Override
    public NodoAST visitExpresionSentencia(ZParser.ExpresionSentenciaContext ctx) {
        NodoExprComun expr = (NodoExprComun) visit(ctx.expresion());
        return new ExpresionComoSentenciaZ(linea(ctx), columna(ctx), expr);
    }

    // CONDICIONAL Y SWITCH
    /** 'if (c) ... else ...'  ->  NodoSentencia.Condicional. */
    @Override
    public NodoAST visitCondicional(ZParser.CondicionalContext ctx) {
        NodoExprComun condicion = (NodoExprComun) visit(ctx.expresion());
        List<NodoSentenciaComun> cuerpoSi = construirCuerpo(ctx.sentenciaOBloque(0));
        List<NodoSentenciaComun> cuerpoSino = ctx.ELSE() != null
                ? construirCuerpo(ctx.sentenciaOBloque(1))
                : null;
        return new CondicionalZ(linea(ctx), columna(ctx), condicion, cuerpoSi, cuerpoSino);
    }

    @Override
    public NodoAST visitSentenciaOBloque(ZParser.SentenciaOBloqueContext ctx) {
        return null;
    }

    /** 'switch (expr) { case ... default ... }'  ->  NodoSentencia.Switch. */
    @Override
    public NodoAST visitSwitchSentencia(ZParser.SwitchSentenciaContext ctx) {
        NodoExprComun expresion = (NodoExprComun) visit(ctx.expresion());

        List<CasoSwitchZ> casos = new ArrayList<>();
        for (ZParser.CasoSwitchContext c : ctx.casoSwitch()) {
            NodoAST nodo = visit(c);
            if (nodo instanceof CasoSwitchZ caso) casos.add(caso);
        }

        CasoDefaultZ casoDefault = null;
        if (ctx.casoDefault() != null) {
            NodoAST nodo = visit(ctx.casoDefault());
            if (nodo instanceof CasoDefaultZ cd) casoDefault = cd;
        }

        return new SwitchZ(linea(ctx), columna(ctx), expresion, casos, casoDefault);
    }

    /** 'case valor: ...'  ->  NodoSentencia.CasoSwitch. */
    @Override
    public NodoAST visitCasoSwitch(ZParser.CasoSwitchContext ctx) {
        NodoExprComun valor = (NodoExprComun) visit(ctx.literal());
        List<NodoSentenciaComun> cuerpo = new ArrayList<>();
        for (ZParser.SentenciaContext s : ctx.sentencia()) {
            NodoAST nodo = visit(s);
            if (nodo instanceof NodoSentenciaComun sentencia) cuerpo.add(sentencia);
        }
        return new CasoSwitchZ(linea(ctx), columna(ctx), valor, cuerpo);
    }

    /** 'default: ...'  ->  NodoSentencia.CasoDefault. */
    @Override
    public NodoAST visitCasoDefault(ZParser.CasoDefaultContext ctx) {
        List<NodoSentenciaComun> cuerpo = new ArrayList<>();
        for (ZParser.SentenciaContext s : ctx.sentencia()) {
            NodoAST nodo = visit(s);
            if (nodo instanceof NodoSentenciaComun sentencia) cuerpo.add(sentencia);
        }
        return new CasoDefaultZ(linea(ctx), columna(ctx), cuerpo);
    }

    // CICLOS
    /** 'for (init; cond; act) { ... }'  ->  NodoSentencia.CicloPara. */
    @Override
    public NodoAST visitCicloFor(ZParser.CicloForContext ctx) {
        NodoSentenciaComun inicializacion = ctx.forInit() != null ? (NodoSentenciaComun) visit(ctx.forInit()) : null;
        NodoExprComun condicion = ctx.expresion() != null ? (NodoExprComun) visit(ctx.expresion()) : null;
        NodoSentenciaComun actualizacion = ctx.forActualizacion() != null ? (NodoSentenciaComun) visit(ctx.forActualizacion()) : null;
        List<NodoSentenciaComun> cuerpo = construirCuerpo(ctx.sentenciaOBloque());
        return new CicloParaZ(linea(ctx), columna(ctx), inicializacion, condicion, actualizacion, cuerpo);
    }

    /** 'tipo ID = expr'  ->  DeclaracionVariable;  'expr'  ->  ExpresionComoSentencia. */
    @Override
    public NodoAST visitForInit(ZParser.ForInitContext ctx) {
        //alternativa 1: 'tipo ID = expresion' -> se modela como declaracion
        if (ctx.tipo() != null) {
            String tipo = ctx.tipo().getText();
            String nombre = ctx.ID().getText();
            NodoExprComun valor = (NodoExprComun) visit(ctx.expresion());
            return new DeclaracionVariableZ(linea(ctx), columna(ctx), tipo, nombre, 0, valor);
        }
        //alternativa 2: solo una expresion
        NodoExprComun expr = (NodoExprComun) visit(ctx.expresion());
        return new ExpresionComoSentenciaZ(linea(ctx), columna(ctx), expr);
    }

    /** 'expr ++/--'  ->  ExpresionComoSentencia con IncrementoDecremento;  resto  ->  expresión. */
    @Override
    public NodoAST visitForActualizacion(ZParser.ForActualizacionContext ctx) {
        NodoExprComun base = (NodoExprComun) visit(ctx.expresion());
        if (ctx.INCREMENTO() != null || ctx.DECREMENTO() != null) {
            String operador = ctx.INCREMENTO() != null ? "++" : "--";
            NodoExprComun incremento = new IncrementoDecremento(linea(ctx), columna(ctx), operador, base, false);
            return new ExpresionComoSentenciaZ(linea(ctx), columna(ctx), incremento);
        }
        return new ExpresionComoSentenciaZ(linea(ctx), columna(ctx), base);
    }

    /** 'while (cond) { ... }'  ->  NodoSentencia.CicloMientras. */
    @Override
    public NodoAST visitCicloWhile(ZParser.CicloWhileContext ctx) {
        NodoExprComun condicion = (NodoExprComun) visit(ctx.expresion());
        List<NodoSentenciaComun> cuerpo = construirCuerpo(ctx.sentenciaOBloque());
        return new CicloMientras(linea(ctx), columna(ctx), condicion, cuerpo);
    }

    /** 'do { ... } while (cond);'  ->  NodoSentencia.CicloHacerMientras. */
    @Override
    public NodoAST visitCicloDoWhile(ZParser.CicloDoWhileContext ctx) {
        List<NodoSentenciaComun> cuerpo = construirBloque(ctx.bloque());
        NodoExprComun condicion = (NodoExprComun) visit(ctx.expresion());
        return new CicloHacerMientras(linea(ctx), columna(ctx), cuerpo, condicion);
    }

    // RETORNO
    /** 'return expr?;'  ->  NodoSentencia.Retorno. */
    @Override
    public NodoAST visitRetorno(ZParser.RetornoContext ctx) {
        NodoExprComun valor = ctx.expresion() != null ? (NodoExprComun) visit(ctx.expresion()) : null;
        return new RetornoZ(linea(ctx), columna(ctx), valor);
    }

    /** 'println(expr);'  /  'print(expr);'  ->  NodoSentencia.Imprimir. */
    @Override
    public NodoAST visitImprimir(ZParser.ImprimirContext ctx) {
        boolean saltoDeLinea = ctx.PRINTLN() != null;
        NodoExprComun expresion = (NodoExprComun) visit(ctx.expresion());
        return new ImprimirZ(linea(ctx), columna(ctx), saltoDeLinea, expresion);
    }

    /** 'readln();'  ->  NodoSentencia.Leer. */
    @Override
    public NodoAST visitLeer(ZParser.LeerContext ctx) { return new LeerZ(linea(ctx), columna(ctx)); }


    /** 'break;'  ->  NodoSentencia.Romper. */
    @Override
    public NodoAST visitRomper(ZParser.RomperContext ctx) { return new RomperZ(linea(ctx), columna(ctx)); }


    /** 'continue;'  ->  NodoSentencia.Continuar. */
    @Override
    public NodoAST visitContinuar(ZParser.ContinuarContext ctx) { return new ContinuarZ(linea(ctx), columna(ctx)); }


    //metodos para la herencia
    @Override
    public NodoAST visitLlamadaSuperConstructor(ZParser.LlamadaSuperConstructorContext ctx) {
        List<NodoExprComun> argumentos = construirArgumentos(ctx.argumentos());
        return new LlamadaSuperConstructorZ(linea(ctx), columna(ctx), argumentos);
    }

    /** 'objeto.nombre(args)'  ->  NodoExpr.LlamadaMetodo. */
    @Override
    public NodoAST visitExprLlamadaMetodo(ZParser.ExprLlamadaMetodoContext ctx) {
        NodoExprComun objeto = (NodoExprComun) visit(ctx.expresion());
        String nombre = ctx.ID().getText();
        List<NodoExprComun> argumentos = construirArgumentos(ctx.argumentos());
        return new LlamadaMetodo(linea(ctx), columna(ctx), objeto, nombre, argumentos);
    }

    /** 'a < b', 'a > b', 'a <= b' o 'a >= b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprRelacional(ZParser.ExprRelacionalContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    /** 'a == b' o 'a != b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprIgualdad(ZParser.ExprIgualdadContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    /** Identificador como expresión  ->  NodoExpr.Identificador. */
    @Override
    public NodoAST visitExprIdentificador(ZParser.ExprIdentificadorContext ctx) {
        return new Identificador(linea(ctx), columna(ctx), ctx.ID().getText());
    }

    // ACCESOS Y LLAMADAS
    /** 'objeto.atributo'  ->  NodoExpr.AccesoAtributo. */
    @Override
    public NodoAST visitExprAccesoAtributo(ZParser.ExprAccesoAtributoContext ctx) {
        NodoExprComun objeto = (NodoExprComun) visit(ctx.expresion());
        return new AccesoAtributo(linea(ctx), columna(ctx), objeto, ctx.ID().getText());
    }

    /** 'new Clase(args)'  ->  NodoExpr.InstanciaObjeto. */
    @Override
    public NodoAST visitExprInstanciacionObjeto(ZParser.ExprInstanciacionObjetoContext ctx) {
        String tipoClase = ctx.ID().getText();
        List<NodoExprComun> argumentos = construirArgumentos(ctx.argumentos());
        return new InstanciaObjetoZ(linea(ctx), columna(ctx), tipoClase, argumentos);
    }

    /** '-expr' o '!expr'  ->  NodoExpr.Unaria. */
    @Override
    public NodoAST visitExprUnaria(ZParser.ExprUnariaContext ctx) {
        String operador = ctx.MENOS() != null ? "-" : "!";
        NodoExprComun operando = (NodoExprComun) visit(ctx.expresion());
        return new UnariaZ(linea(ctx), columna(ctx), operador, operando);
    }

    @Override
    public NodoAST visitExprLlamadaMetodoSuper(ZParser.ExprLlamadaMetodoSuperContext ctx) {
        String nombre = ctx.ID().getText();
        List<NodoExprComun> argumentos = construirArgumentos(ctx.argumentos());
        return new LlamadaMetodoSuperZ(linea(ctx), columna(ctx), nombre, argumentos);
    }

    /** 'cond ? a : b'  ->  NodoExpr.Ternaria. */
    @Override
    public NodoAST visitExprTernaria(ZParser.ExprTernariaContext ctx) {
        NodoExprComun condicion = (NodoExprComun) visit(ctx.expresion(0));
        NodoExprComun siVerdadero = (NodoExprComun) visit(ctx.expresion(1));
        NodoExprComun siFalso = (NodoExprComun) visit(ctx.expresion(2));
        return new TernariaZ(linea(ctx), columna(ctx), condicion, siVerdadero, siFalso);
    }

    /** 'arreglo[indice]'  ->  NodoExpr.AccesoArray. */
    @Override
    public NodoAST visitExprAccesoArray(ZParser.ExprAccesoArrayContext ctx) {
        NodoExprComun arreglo = (NodoExprComun) visit(ctx.expresion(0));
        NodoExprComun indice = (NodoExprComun) visit(ctx.expresion(1));
        return new AccesoArray(linea(ctx), columna(ctx), arreglo, indice);
    }

    /** 'a + b' o 'a - b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprSumaResta(ZParser.ExprSumaRestaContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    /** 'a && b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprAnd(ZParser.ExprAndContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), "&&");
    }

    // EXPRESIONES BASICAS
    /** '(expr)'  ->  devuelve la expresión interna. */
    @Override
    public NodoAST visitExprParentesis(ZParser.ExprParentesisContext ctx) { return visit(ctx.expresion()); }


    /** 'a || b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprOr(ZParser.ExprOrContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), "||");
    }

    /** 'nombre(args)'  ->  NodoExpr.LlamadaFuncion. */
    @Override
    public NodoAST visitExprLlamadaFuncion(ZParser.ExprLlamadaFuncionContext ctx) {
        String nombre = ctx.ID().getText();
        List<NodoExprComun> argumentos = construirArgumentos(ctx.argumentos());
        return new LlamadaFuncion(linea(ctx), columna(ctx), nombre, argumentos);
    }

    // OPERACIONES BINARIAS
    /** 'a * b', 'a / b' o 'a % b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprMultiplicacion(ZParser.ExprMultiplicacionContext ctx) {
        return construirBinaria(ctx, ctx.expresion(0), ctx.expresion(1), ctx.getChild(1).getText());
    }

    /** Literal como expresión. */
    @Override
    public NodoAST visitExprLiteral(ZParser.ExprLiteralContext ctx) { return visit(ctx.literal()); }


    /** 'this'  ->  NodoExpr.ObjetoActual. */
    @Override
    public NodoAST visitExprThis(ZParser.ExprThisContext ctx) {
        return new ObjetoActualZ(linea(ctx), columna(ctx));
    }

    /** '++/-- expr'  ->  NodoExpr.IncrementoDecremento (prefijo). */
    @Override
    public NodoAST visitExprPreIncrementoDecremento(ZParser.ExprPreIncrementoDecrementoContext ctx) {
        NodoExprComun operando = (NodoExprComun) visit(ctx.expresion());
        String operador = ctx.INCREMENTO() != null ? "++" : "--";
        return new IncrementoDecremento(linea(ctx), columna(ctx), operador, operando, true);
    }

    // INCREMENTO/DECREMENTO Y OPERACIONES UNARIAS
    /** 'expr ++/--'  ->  NodoExpr.IncrementoDecremento (postfijo). */
    @Override
    public NodoAST visitExprPostIncrementoDecremento(ZParser.ExprPostIncrementoDecrementoContext ctx) {
        NodoExprComun operando = (NodoExprComun) visit(ctx.expresion());
        String operador = ctx.INCREMENTO() != null ? "++" : "--";
        return new IncrementoDecremento(linea(ctx), columna(ctx), operador, operando, false);
    }

    /** 'new tipo[d1][d2]...'  ->  NodoExpr.ArregloNuevo (dimensiones pueden ser null). */
    @Override
    public NodoAST visitExprArregloNuevo(ZParser.ExprArregloNuevoContext ctx) {
        String tipoBase = ctx.tipo().getText();
        List<NodoExprComun> dimensiones = new ArrayList<>();

        //recorremos los hijos manualmente porque cada '[ ]' puede traer o no una expresion de tamano
        int totalHijos = ctx.getChildCount();
        for (int i = 0; i < totalHijos; i++) {
            ParseTree hijo = ctx.getChild(i);
            if (hijo instanceof ZParser.ExpresionContext expCtx) {
                dimensiones.add((NodoExprComun) visit(expCtx));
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
    public NodoAST visitArgumentos(ZParser.ArgumentosContext ctx) { return null; }


    /** Literal: int, double, String, char, bool o null. */
    @Override
    public NodoAST visitLiteral(ZParser.LiteralContext ctx) {
        if (ctx.ENTERO_LIT() != null) {
            return new LiteralEntero(linea(ctx), columna(ctx), Integer.parseInt(ctx.ENTERO_LIT().getText()));
        }
        if (ctx.DECIMAL_LIT() != null) {
            return new LiteralDecimal(linea(ctx), columna(ctx), Double.parseDouble(ctx.DECIMAL_LIT().getText()));
        }
        if (ctx.CADENA_LIT() != null) {
            String texto = ctx.CADENA_LIT().getText();
            return new LiteralCadena(linea(ctx), columna(ctx), texto.substring(1, texto.length() - 1));
        }
        if (ctx.CARACTER_LIT() != null) {
            String texto = ctx.CARACTER_LIT().getText();
            return new LiteralCaracter(linea(ctx), columna(ctx), texto.charAt(1));
        }
        if (ctx.TRUE() != null) {
            return new LiteralBool(linea(ctx), columna(ctx), true);
        }
        if (ctx.FALSE() != null) {
            return new LiteralBool(linea(ctx), columna(ctx), false);
        }
        return new LiteralNuloZ(linea(ctx), columna(ctx));
    }


    // HELPERS

    /** Convierte 'sentenciaOBloque' (con o sin llaves) a una lista uniforme. */
    private List<NodoSentenciaComun> construirCuerpo(ZParser.SentenciaOBloqueContext ctx) {
        if (ctx.bloque() != null) {
            return construirBloque(ctx.bloque());
        }
        NodoAST nodo = visit(ctx.sentencia());
        List<NodoSentenciaComun> cuerpo = new ArrayList<>();
        if (nodo instanceof NodoSentenciaComun sentencia) cuerpo.add(sentencia);
        return cuerpo;
    }

    /** Convierte las sentencias de un bloque en lista de nodos. */
    private List<NodoSentenciaComun> construirBloque(ZParser.BloqueContext ctx) {
        List<NodoSentenciaComun> cuerpo = new ArrayList<>();
        if (ctx == null) return cuerpo;
        for (ZParser.SentenciaContext s : ctx.sentencia()) {
            NodoAST nodo = visit(s);
            if (nodo instanceof NodoSentenciaComun sentencia) cuerpo.add(sentencia);
        }
        return cuerpo;
    }

    /** Construye un NodoExpr.Binaria a partir de dos subexpresiones. */
    private NodoExprComun construirBinaria(org.antlr.v4.runtime.ParserRuleContext ctx,
                                      ZParser.ExpresionContext izqCtx,
                                      ZParser.ExpresionContext derCtx,
                                      String operador) {
        NodoExprComun izq = (NodoExprComun) visit(izqCtx);
        NodoExprComun der = (NodoExprComun) visit(derCtx);
        return new Binaria(linea(ctx), columna(ctx), operador, izq, der);
    }

    /** Convierte los argumentos del parser en lista de expresiones. */
    private List<NodoExprComun> construirArgumentos(ZParser.ArgumentosContext ctx) {
        List<NodoExprComun> argumentos = new ArrayList<>();
        if (ctx == null) return argumentos;
        for (ZParser.ExpresionContext e : ctx.expresion()) {
            NodoAST nodo = visit(e);
            if (nodo instanceof NodoExprComun expr) argumentos.add(expr);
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
            NodoAST nodo = visit(p);
            if (nodo instanceof NodoParametroZ param) parametros.add(param);
        }
        return parametros;
    }

    private int linea(org.antlr.v4.runtime.ParserRuleContext ctx) { return ctx.getStart().getLine(); }

    private int columna(org.antlr.v4.runtime.ParserRuleContext ctx) { return ctx.getStart().getCharPositionInLine(); }
}
