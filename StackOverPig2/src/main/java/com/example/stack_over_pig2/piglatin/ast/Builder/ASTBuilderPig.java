package com.example.stack_over_pig2.piglatin.ast.Builder;

import com.example.piglatin.analizador.gramatica.PigParser;
import com.example.piglatin.analizador.gramatica.PigParserBaseVisitor;
import com.example.stack_over_pig2.piglatin.ast.nodos.*;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.*;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.IncrementoDecrementoP;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;

import java.util.ArrayList;
import java.util.List;

public class ASTBuilderPig extends PigParserBaseVisitor<NodoASTpig> {

    // PROGRAMA
    /** Regla inicial: arma NodoPrograma con importaciones, variables y main. */
    @Override
    public NodoASTpig visitPrograma(PigParser.ProgramaContext ctx) {
        // Importaciones
        List<NodoImportacionP> importaciones = new ArrayList<>();
        for (PigParser.ImportacionContext imp : ctx.importacion()) {
            NodoASTpig nodo = visit(imp);
            if (nodo instanceof NodoImportacionP ni) importaciones.add(ni);
        }
        // Variables globales (opcional)
        List<NodoSentenciaP> variablesGlobales = new ArrayList<>();
        if (ctx.seccionVariables() != null) {
            for (PigParser.DeclaracionVarContext d : ctx.seccionVariables().declaracionVar()) {
                NodoASTpig nodo = visit(d);
                if (nodo instanceof NodoSentenciaP ns) variablesGlobales.add(ns);
            }
        }
        // Cuerpo del MAIOR
        List<NodoSentenciaP> cuerpoMain = new ArrayList<>();
        if (ctx.seccionMain() != null) {
            for (PigParser.SentenciaContext s : ctx.seccionMain().sentencia()) {
                NodoASTpig nodo = visit(s);
                if (nodo instanceof NodoSentenciaP ns) cuerpoMain.add(ns);
            }
        }
        return new NodoProgramaP(linea(ctx), columna(ctx), importaciones, variablesGlobales, cuerpoMain);
    }

    // IMPORTACIONES
    /** 'import ruta.y' -> NodoImportacion con la ruta como texto. */
    @Override
    public NodoASTpig visitImportacion(PigParser.ImportacionContext ctx) {
        String ruta = ctx.rutaArchivo().getText();
        return new NodoImportacionP(linea(ctx), columna(ctx), ruta);
    }

    @Override
    public NodoASTpig visitRutaArchivo(PigParser.RutaArchivoContext ctx) { return null; }

    @Override
    public NodoASTpig visitTipoArchivo(PigParser.TipoArchivoContext ctx) { return null; }

    @Override
    public NodoASTpig visitSeccionVariables(PigParser.SeccionVariablesContext ctx) { return null;}

    @Override
    public NodoASTpig visitSeccionMain(PigParser.SeccionMainContext ctx) { return null; }

    // DECLARACIONES
    /** Regla contenedora: delega al hijo real. */
    @Override
    public NodoASTpig visitDeclaracionVar(PigParser.DeclaracionVarContext ctx) { return visit(ctx.getChild(0)); }

    /** 'esto x : tipo valor'  ->  NodoSentencia.DeclaracionVariable. */
    @Override
    public NodoASTpig visitVariable(PigParser.VariableContext ctx) {
        String nombre = ctx.ID().getText();

        // Caso 1: tipo primitivo con inicialización opcional
        if (ctx.tipoPrimitivo() != null) {
            String tipo = ctx.tipoPrimitivo().getText();
            NodoExprP inicializacion = ctx.expr() != null ? (NodoExprP) visit(ctx.expr()) : null;
            return new DeclaracionVariableP(linea(ctx), columna(ctx), tipo, nombre, inicializacion);
        }

        // Caso 2: null con tipo explícito -> 'esto x : null : Tipo ;'
        if (ctx.NULL_LIT() != null) {
            String tipo = ctx.tipo().getText();
            NodoExprP inicializacion = new LiteralNuloP(linea(ctx), columna(ctx));
            return new DeclaracionVariableP(linea(ctx), columna(ctx), tipo, nombre, inicializacion);
        }

        // Caso 3: expresión (incluye 'novus ... : Tipo')
        NodoExprP inicializacion = (NodoExprP) visit(ctx.expr());
        String tipo = null;
        if (inicializacion instanceof InstanciaObjetoP inst) {
            tipo = inst.tipoDeclarado() != null ? inst.tipoDeclarado() : inst.tipoClase();
        }
        return new DeclaracionVariableP(linea(ctx), columna(ctx), tipo, nombre, inicializacion);
    }

    @Override
    public NodoASTpig visitTipoPrimitivo(PigParser.TipoPrimitivoContext ctx) { return null; }

    @Override
    public NodoASTpig visitTipo(PigParser.TipoContext ctx) { return null; }

    /** 'series a[N] : tipo { ... }'  ->  NodoSentencia.DeclaracionArreglo. */
    @Override
    public NodoASTpig visitArreglo(PigParser.ArregloContext ctx) {
        String tipo = ctx.tipo().getText();
        String nombre = ctx.ID().getText();
        int tamano = Integer.parseInt(ctx.INT().getText());

        List<NodoExprP> inicializacion = new ArrayList<>();
        if (ctx.listaExpr() != null) {
            for (PigParser.ExprContext e : ctx.listaExpr().expr()) {
                NodoASTpig nodo = visit(e);
                if (nodo instanceof NodoExprP ne) inicializacion.add(ne);
            }
        }
        return new DeclaracionArregloP(linea(ctx), columna(ctx), tipo, nombre, tamano, inicializacion);
    }

    @Override
    public NodoASTpig visitListaExpr(PigParser.ListaExprContext ctx) { return null; }

    /** 'esto x : Tipo { ... }'  ->  NodoSentencia.DeclaracionStruct. */
    @Override
    public NodoASTpig visitStructInstancia(PigParser.StructInstanciaContext ctx) {
        String nombre = ctx.ID(0).getText();
        String tipo = ctx.ID(1).getText();

        List<NodoExprP> inicializacion = new ArrayList<>();
        if (ctx.literalStruct() != null && ctx.literalStruct().listaExpr() != null) {
            for (PigParser.ExprContext e : ctx.literalStruct().listaExpr().expr()) {
                NodoASTpig nodo = visit(e);
                if (nodo instanceof NodoExprP ne) inicializacion.add(ne);
            }
        }
        return new DeclaracionStructP(linea(ctx), columna(ctx), tipo, nombre, inicializacion);
    }

    @Override
    public NodoASTpig visitLiteralStruct(PigParser.LiteralStructContext ctx) { return null; }

    // SENTENCIAS
    /** Regla contenedora: delega al hijo. Detecta llamada a metodo como sentencia. */
    @Override
    public NodoASTpig visitSentencia(PigParser.SentenciaContext ctx) {
        if (ctx.llamadaMetodo() != null) {
            NodoExprP llamada = (NodoExprP) visit(ctx.llamadaMetodo());
            return new LlamadaMetodoSentenciaP(linea(ctx), columna(ctx), (LlamadaMetodoP) llamada);
        }
        // Llamada a función suelta como sentencia: 'nombre(args) ;'
        if (ctx.llamadaFuncion() != null) {
            NodoExprP llamada = (NodoExprP) visit(ctx.llamadaFuncion());
            return new LlamadaFuncionSentenciaP(linea(ctx), columna(ctx),
                    (LlamadaFuncionP) llamada);
        }
        return visit(ctx.getChild(0));
    }

    /** 'ref = expr'  ->  NodoSentencia.Asignacion. */
    @Override
    public NodoASTpig visitAsignacion(PigParser.AsignacionContext ctx) {
        NodoExprP destino = (NodoExprP) visit(ctx.referencia());
        NodoExprP valor = (NodoExprP) visit(ctx.expr());
        return new AsignacionP(linea(ctx), columna(ctx), destino, valor);
    }

    /** 'ref.ID'  ->  NodoExpr.AccesoAtributo. */
    @Override
    public NodoASTpig visitAccesoAtributo(PigParser.AccesoAtributoContext ctx) {
        NodoExprP base = (NodoExprP) visit(ctx.referencia());
        return new AccesoAtributoP(linea(ctx), columna(ctx), base, ctx.ID().getText());
    }

    /** 'ref[expr]'  ->  NodoExpr.AccesoArray. */
    @Override
    public NodoASTpig visitAccesoArray(PigParser.AccesoArrayContext ctx) {
        NodoExprP base = (NodoExprP) visit(ctx.referencia());
        NodoExprP indice = (NodoExprP) visit(ctx.expr());
        return new AccesoArrayP(linea(ctx), columna(ctx), base, indice);
    }

    // REFERENCIAS
    /** 'ID'  ->  NodoExpr.Identificador. */
    @Override
    public NodoASTpig visitReferenciaBase(PigParser.ReferenciaBaseContext ctx) {
        return new IdentificadorP(linea(ctx), columna(ctx), ctx.ID().getText());
    }

    /** 'obj.metodo(args)'  ->  NodoExpr.LlamadaMetodo. */
    @Override
    public NodoASTpig visitLlamadaMetodo(PigParser.LlamadaMetodoContext ctx) {
        NodoExprP objeto = (NodoExprP) visit(ctx.referencia());
        String nombre = ctx.ID().getText();
        List<NodoExprP> argumentos = construirArgumentos(ctx.listaArgumentos());
        return new LlamadaMetodoP(linea(ctx), columna(ctx), objeto, nombre, argumentos);
    }

    // INCREMENTO / DECREMENTO
    /** 'ref++' o 'ref--'  ->  NodoSentencia.IncrementoDecremento. */
    @Override
    public NodoASTpig visitIncrementoDecremento(PigParser.IncrementoDecrementoContext ctx) {
        NodoExprP operando = (NodoExprP) visit(ctx.referencia());
        String op = ctx.INC() != null ? "++" : "--";
        boolean prefijo = ctx.getChild(0) != ctx.referencia();
        return new IncrementoDecrementoP(linea(ctx), columna(ctx), op, operando, prefijo);
    }

    // CONDICIONAL
    /** 'si ... aliter ... aliter ...'  ->  NodoSentencia.Condicional. */
    @Override
    public NodoASTpig visitCondicional(PigParser.CondicionalContext ctx) {
        NodoExprP condicion = (NodoExprP) visit(ctx.expr());
        List<NodoSentenciaP> cuerpoSi = construirBloque(ctx.bloqueSentencias());

        List<RamaAliterP> ramasAliter = new ArrayList<>();
        for (PigParser.RamaAliterContext r : ctx.ramaAliter()) {
            NodoExprP condAliter = (NodoExprP) visit(r.expr());
            List<NodoSentenciaP> cuerpo = construirBloque(r.bloqueSentencias());
            ramasAliter.add(new RamaAliterP(linea(r), columna(r), condAliter, cuerpo));
        }

        List<NodoSentenciaP> cuerpoAliter = null;
        if (ctx.ramaElse() != null) {
            cuerpoAliter = construirBloque(ctx.ramaElse().bloqueSentencias());
        }

        return new CondicionalP(linea(ctx), columna(ctx), condicion, cuerpoSi, ramasAliter, cuerpoAliter);
    }

    @Override
    public NodoASTpig visitBloqueSentencias(PigParser.BloqueSentenciasContext ctx) { return null; }

    @Override
    public NodoASTpig visitRamaAliter(PigParser.RamaAliterContext ctx) { return null; }


    @Override
    public NodoASTpig visitRamaElse(PigParser.RamaElseContext ctx) { return null;}

    // CICLOS
    /** 'dum (cond) { ... } finis'  ->  NodoSentencia.CicloDum. */
    @Override
    public NodoASTpig visitCicloDum(PigParser.CicloDumContext ctx) {
        NodoExprP condicion = (NodoExprP) visit(ctx.expr());
        List<NodoSentenciaP> cuerpo = new ArrayList<>();
        for (PigParser.SentenciaContext s : ctx.sentencia()) {
            NodoASTpig nodo = visit(s);
            if (nodo instanceof NodoSentenciaP ns) cuerpo.add(ns);
        }
        return new CicloDumP(linea(ctx), columna(ctx), condicion, cuerpo);
    }

    /** 'facere { ... } dum (cond);'  ->  NodoSentencia.CicloFacere. */
    @Override
    public NodoASTpig visitCicloFacere(PigParser.CicloFacereContext ctx) {
        List<NodoSentenciaP> cuerpo = new ArrayList<>();
        for (PigParser.SentenciaContext s : ctx.sentencia()) {
            NodoASTpig nodo = visit(s);
            if (nodo instanceof NodoSentenciaP ns) cuerpo.add(ns);
        }
        NodoExprP condicion = (NodoExprP) visit(ctx.expr());
        return new CicloFacereP(linea(ctx), columna(ctx), cuerpo, condicion);
    }

    /** 'per (init; cond; act) { ... }'  ->  NodoSentencia.CicloPer. */
    @Override
    public NodoASTpig visitCicloPer(PigParser.CicloPerContext ctx) {
        NodoSentenciaP inicializacion = (NodoSentenciaP) visit(ctx.variable());
        NodoExprP condicion = (NodoExprP) visit(ctx.expr());
        NodoSentenciaP actualizacion = (NodoSentenciaP) visit(ctx.incremento());

        List<NodoSentenciaP> cuerpo = new ArrayList<>();
        for (PigParser.SentenciaContext s : ctx.sentencia()) {
            NodoASTpig nodo = visit(s);
            if (nodo instanceof NodoSentenciaP ns) cuerpo.add(ns);
        }
        return new CicloPerP(linea(ctx), columna(ctx), inicializacion, condicion, actualizacion, cuerpo);
    }

    /** 'ref++' / 'ref--' / 'ref = expr'  ->  sentencia. */
    @Override
    public NodoASTpig visitIncremento(PigParser.IncrementoContext ctx) {
        NodoExprP operando = (NodoExprP) visit(ctx.referencia());
        if (ctx.INC() != null || ctx.DEC() != null) {
            String op = ctx.INC() != null ? "++" : "--";
            return new IncrementoDecrementoP(linea(ctx), columna(ctx), op, operando, false);
        }
        NodoExprP valor = (NodoExprP) visit(ctx.expr());
        return new AsignacionP(linea(ctx), columna(ctx), operando, valor);
    }

    // INTERRUPCION DE CICLO
    /** 'perge' o 'interrumpe'  ->  NodoSentencia.InterrupcionCiclo. */
    @Override
    public NodoASTpig visitInterrupcionCiclo(PigParser.InterrupcionCicloContext ctx) {
        String tipo = ctx.PERGE() != null ? "perge" : "interrumpe";
        return new InterrupcionCicloP(linea(ctx), columna(ctx), tipo);
    }

    // LECTURA / ESCRITURA
    /** 'var <<'  o  '<<'  ->  NodoSentencia.Lectura. */
    @Override
    public NodoASTpig visitLectura(PigParser.LecturaContext ctx) {
        String variable = ctx.ID() != null ? ctx.ID().getText() : null;
        return new LecturaP(linea(ctx), columna(ctx), variable);
    }

    /** '>> a >> b >> c;'  ->  NodoSentencia.Escritura. */
    @Override
    public NodoASTpig visitEscritura(PigParser.EscrituraContext ctx) {
        List<NodoExprP> valores = new ArrayList<>();
        for (PigParser.ExprContext e : ctx.expr()) {
            NodoASTpig nodo = visit(e);
            if (nodo instanceof NodoExprP ne) valores.add(ne);
        }
        return new EscrituraP(linea(ctx), columna(ctx), valores);
    }

    // LLAMADA A FUNCION
    /** 'nombre(args)'  ->  NodoExpr.LlamadaFuncion. */
    @Override
    public NodoASTpig visitLlamadaFuncion(PigParser.LlamadaFuncionContext ctx) {
        String nombre = ctx.ID().getText();
        List<NodoExprP> argumentos = construirArgumentos(ctx.listaArgumentos());
        return new LlamadaFuncionP(linea(ctx), columna(ctx), nombre, argumentos);
    }

    @Override
    public NodoASTpig visitListaArgumentos(PigParser.ListaArgumentosContext ctx) { return null; }

    /** 'falsus'  ->  NodoExpr.LiteralBool (false). */
    @Override
    public NodoASTpig visitExprFalsus(PigParser.ExprFalsusContext ctx) {
        return new LiteralBoolP(linea(ctx), columna(ctx), false);
    }

    /** 'x++' o 'x--'  ->  NodoExpr.IncrementoDecremento (postfijo). */
    @Override
    public NodoASTpig visitExprIncDecPostfijo(PigParser.ExprIncDecPostfijoContext ctx) {
        NodoExprP operando = new IdentificadorP(linea(ctx), columna(ctx), ctx.ID().getText());
        String op = ctx.INC() != null ? "++" : "--";
        return new IncrementoDecrementoP(linea(ctx), columna(ctx), op, operando, false);
    }

    /** 'a < b', 'a > b', 'a <= b' o 'a >= b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTpig visitExprRelacional(PigParser.ExprRelacionalContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), ctx.getChild(1).getText());
    }

    @Override
    public NodoASTpig visitExprNegacionUnaria(PigParser.ExprNegacionUnariaContext ctx) {
        NodoExprP operando = (NodoExprP) visit(ctx.expr());
        return new UnariaP(linea(ctx), columna(ctx), "-", operando);
    }

    // EXPRESIONES
    /** '(expr)'  ->  devuelve la expresión interna. */
    @Override
    public NodoASTpig visitExprParentesis(PigParser.ExprParentesisContext ctx) {
        return visit(ctx.expr());
    }

    /** '{ a, b, c }'  ->  NodoExpr.ListaLiteral. */
    @Override
    public NodoASTpig visitExprLiteralCompuesto(PigParser.ExprLiteralCompuestoContext ctx) {
        List<NodoExprP> elementos = new ArrayList<>();
        if (ctx.listaExpr() != null) {
            for (PigParser.ExprContext e : ctx.listaExpr().expr()) {
                NodoASTpig nodo = visit(e);
                if (nodo instanceof NodoExprP ne) elementos.add(ne);
            }
        }
        return new ListaLiteralP(linea(ctx), columna(ctx), elementos);
    }

    /** '++x' o '--x'  ->  NodoExpr.IncrementoDecremento (prefijo). */
    @Override
    public NodoASTpig visitExprIncDecPrefijo(PigParser.ExprIncDecPrefijoContext ctx) {
        NodoExprP operando = new IdentificadorP(linea(ctx), columna(ctx), ctx.ID().getText());
        String op = ctx.INC() != null ? "++" : "--";
        return new IncrementoDecrementoP(linea(ctx), columna(ctx), op, operando, true);
    }

    /** 'obj.metodo(args)'  ->  NodoExpr.LlamadaMetodo. */
    @Override
    public NodoASTpig visitExprLlamadaMetodo(PigParser.ExprLlamadaMetodoContext ctx) {
        NodoExprP objeto = (NodoExprP) visit(ctx.expr());
        String nombre = ctx.ID().getText();
        List<NodoExprP> argumentos = construirArgumentos(ctx.listaArgumentos());
        return new LlamadaMetodoP(linea(ctx), columna(ctx), objeto, nombre, argumentos);
    }

    /** Llamada a función como expresión. */
    @Override
    public NodoASTpig visitExprLlamada(PigParser.ExprLlamadaContext ctx) {
        return visit(ctx.llamadaFuncion());
    }

    /** 'a + b' o 'a - b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTpig visitExprSumaResta(PigParser.ExprSumaRestaContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), ctx.getChild(1).getText());
    }

    /** 'a || b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTpig visitExprOr(PigParser.ExprOrContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), "||");
    }

    @Override
    public NodoASTpig visitExprNulo(PigParser.ExprNuloContext ctx) {
        return new LiteralNuloP(linea(ctx), columna(ctx));
    }

    /** Texto  ->  NodoExpr.LiteralTexto. */
    @Override
    public NodoASTpig visitExprTexto(PigParser.ExprTextoContext ctx) {
        String texto = ctx.STRING().getText();
        return new LiteralTextoP(linea(ctx), columna(ctx), texto.substring(1, texto.length() - 1));
    }

    /** Entero  ->  NodoExpr.LiteralEntero. */
    @Override
    public NodoASTpig visitExprEntero(PigParser.ExprEnteroContext ctx) {
        return new LiteralEnteroP(linea(ctx), columna(ctx), Integer.parseInt(ctx.INT().getText()));
    }

    /** 'a == b' o 'a != b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTpig visitExprIgualdad(PigParser.ExprIgualdadContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), ctx.getChild(1).getText());
    }

    /** 'a && b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTpig visitExprAnd(PigParser.ExprAndContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), "&&");
    }

    /** 'verum'  ->  NodoExpr.LiteralBool (true). */
    @Override
    public NodoASTpig visitExprVerum(PigParser.ExprVerumContext ctx) {
        return new LiteralBoolP(linea(ctx), columna(ctx), true);
    }

    /** Referencia como expresión. */
    @Override
    public NodoASTpig visitExprReferencia(PigParser.ExprReferenciaContext ctx) {
        return visit(ctx.referencia());
    }

    /** 'a * b' o 'a / b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoASTpig visitExprMulDiv(PigParser.ExprMulDivContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), ctx.getChild(1).getText());
    }

    /** Caracter  ->  NodoExpr.LiteralCaracter. */
    @Override
    public NodoASTpig visitExprCaracter(PigParser.ExprCaracterContext ctx) {
        String texto = ctx.CHAR().getText();
        return new LiteralCaracterP(linea(ctx), columna(ctx), texto.charAt(1));
    }

    /** 'novus Clase(args)'  ->  NodoExpr.InstanciaObjeto. */
    @Override
    public NodoASTpig visitExprInstanciaObjeto(PigParser.ExprInstanciaObjetoContext ctx) {
        //   novus Persona(...)          -> [Persona]
        //   novus Persona(...) : Persona -> [Persona, Persona]
        String tipoClase = ctx.ID(0).getText();
        String tipoDeclarado = ctx.ID().size() > 1 ? ctx.ID(1).getText() : null;

        List<NodoExprP> argumentos = construirArgumentos(ctx.listaArgumentos());
        return new InstanciaObjetoP(linea(ctx), columna(ctx), tipoClase, argumentos, tipoDeclarado);
    }

    /** Decimal  ->  NodoExpr.LiteralDecimal. */
    @Override
    public NodoASTpig visitExprDecimal(PigParser.ExprDecimalContext ctx) {
        return new LiteralDecimalP(linea(ctx), columna(ctx), Double.parseDouble(ctx.FLOAT().getText()));
    }

    // HELPERS

    /** Convierte los argumentos del parser en lista de expresiones. */
    private List<NodoExprP> construirArgumentos(PigParser.ListaArgumentosContext ctx) {
        List<NodoExprP> argumentos = new ArrayList<>();
        if (ctx == null) return argumentos;
        for (PigParser.ExprContext e : ctx.expr()) {
            NodoASTpig nodo = visit(e);
            if (nodo instanceof NodoExprP ne) argumentos.add(ne);
        }
        return argumentos;
    }

    /** Construye un NodoExpr.Binaria a partir de dos subexpresiones. */
    private NodoExprP construirBinaria(org.antlr.v4.runtime.ParserRuleContext ctx,
                                      PigParser.ExprContext izqCtx,
                                      PigParser.ExprContext derCtx,
                                      String operador) {
        NodoExprP izq = (NodoExprP) visit(izqCtx);
        NodoExprP der = (NodoExprP) visit(derCtx);
        return new BinariaP(linea(ctx), columna(ctx), operador, izq, der);
    }

    /** Convierte las sentencias de un bloque en lista de nodos. */
    private List<NodoSentenciaP> construirBloque(PigParser.BloqueSentenciasContext ctx) {
        List<NodoSentenciaP> cuerpo = new ArrayList<>();
        if (ctx == null) return cuerpo;
        for (PigParser.SentenciaContext s : ctx.sentencia()) {
            NodoASTpig nodo = visit(s);
            if (nodo instanceof NodoSentenciaP ns) cuerpo.add(ns);
        }
        return cuerpo;
    }
    private int linea(org.antlr.v4.runtime.ParserRuleContext ctx) { return ctx.getStart().getLine(); }

    private int columna(org.antlr.v4.runtime.ParserRuleContext ctx) { return ctx.getStart().getCharPositionInLine(); }
}
