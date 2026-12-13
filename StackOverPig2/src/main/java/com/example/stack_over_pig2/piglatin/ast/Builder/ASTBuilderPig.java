package com.example.stack_over_pig2.piglatin.ast.Builder;

import com.example.piglatin.analizador.gramatica.PigParser;
import com.example.piglatin.analizador.gramatica.PigParserBaseVisitor;
import com.example.stack_over_pig2.comun.NodoAST;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.comun.NodoSentenciaComun;
import com.example.stack_over_pig2.comun.expr.*;
import com.example.stack_over_pig2.piglatin.ast.nodos.*;
import com.example.stack_over_pig2.piglatin.ast.nodos.expr.*;
import com.example.stack_over_pig2.piglatin.ast.nodos.sentencias.*;

import java.util.ArrayList;
import java.util.List;

public class ASTBuilderPig extends PigParserBaseVisitor<NodoAST> {

    // PROGRAMA
    /** Regla inicial: arma NodoPrograma con importaciones, variables y main. */
    @Override
    public NodoAST visitPrograma(PigParser.ProgramaContext ctx) {
        // Importaciones
        List<NodoImportacionP> importaciones = new ArrayList<>();
        for (PigParser.ImportacionContext imp : ctx.importacion()) {
            NodoAST nodo = visit(imp);
            if (nodo instanceof NodoImportacionP ni) importaciones.add(ni);
        }
        // Variables globales (opcional)
        List<NodoSentenciaComun> variablesGlobales = new ArrayList<>();
        if (ctx.seccionVariables() != null) {
            for (PigParser.DeclaracionVarContext d : ctx.seccionVariables().declaracionVar()) {
                NodoAST nodo = visit(d);
                if (nodo instanceof NodoSentenciaComun ns) variablesGlobales.add(ns);
            }
        }
        // Cuerpo del MAIOR
        List<NodoSentenciaComun> cuerpoMain = new ArrayList<>();
        if (ctx.seccionMain() != null) {
            for (PigParser.SentenciaContext s : ctx.seccionMain().sentencia()) {
                NodoAST nodo = visit(s);
                if (nodo instanceof NodoSentenciaComun ns) cuerpoMain.add(ns);
            }
        }
        return new NodoProgramaP(linea(ctx), columna(ctx), importaciones, variablesGlobales, cuerpoMain);
    }

    // IMPORTACIONES
    /** 'import ruta.y' -> NodoImportacion con la ruta como texto. */
    @Override
    public NodoAST visitImportacion(PigParser.ImportacionContext ctx) {
        String ruta = ctx.rutaArchivo().getText();
        return new NodoImportacionP(linea(ctx), columna(ctx), ruta);
    }

    @Override
    public NodoAST visitRutaArchivo(PigParser.RutaArchivoContext ctx) { return null; }

    @Override
    public NodoAST visitTipoArchivo(PigParser.TipoArchivoContext ctx) { return null; }

    @Override
    public NodoAST visitSeccionVariables(PigParser.SeccionVariablesContext ctx) { return null;}

    @Override
    public NodoAST visitSeccionMain(PigParser.SeccionMainContext ctx) { return null; }

    // DECLARACIONES
    /** Regla contenedora: delega al hijo real. */
    @Override
    public NodoAST visitDeclaracionVar(PigParser.DeclaracionVarContext ctx) { return visit(ctx.getChild(0)); }

    /** 'esto x : tipo valor'  ->  NodoSentencia.DeclaracionVariable. */
    @Override
    public NodoAST visitVariable(PigParser.VariableContext ctx) {
        String nombre = ctx.ID().getText();

        // Caso 1: tipo primitivo con inicialización opcional
        if (ctx.tipoPrimitivo() != null) {
            String tipo = ctx.tipoPrimitivo().getText();
            NodoExprComun inicializacion = ctx.expr() != null ? (NodoExprComun) visit(ctx.expr()) : null;
            return new DeclaracionVariableP(linea(ctx), columna(ctx), tipo, nombre, inicializacion);
        }

        // Caso 2: null con tipo explícito -> 'esto x : null : Tipo ;'
        if (ctx.NULL_LIT() != null) {
            String tipo = ctx.tipo().getText();
            NodoExprComun inicializacion = new LiteralNuloP(linea(ctx), columna(ctx));
            return new DeclaracionVariableP(linea(ctx), columna(ctx), tipo, nombre, inicializacion);
        }

        // Caso 3: expresión (incluye 'novus ... : Tipo')
        NodoExprComun inicializacion = (NodoExprComun) visit(ctx.expr());
        String tipo = null;
        if (inicializacion instanceof InstanciaObjetoP inst) {
            tipo = inst.tipoDeclarado() != null ? inst.tipoDeclarado() : inst.tipoClase();
        }
        return new DeclaracionVariableP(linea(ctx), columna(ctx), tipo, nombre, inicializacion);
    }

    @Override
    public NodoAST visitTipoPrimitivo(PigParser.TipoPrimitivoContext ctx) { return null; }

    @Override
    public NodoAST visitTipo(PigParser.TipoContext ctx) { return null; }

    /** 'series a[N] : tipo { ... }'  ->  NodoSentencia.DeclaracionArreglo. */
    @Override
    public NodoAST visitArreglo(PigParser.ArregloContext ctx) {
        String tipo = ctx.tipo().getText();
        String nombre = ctx.ID().getText();
        int tamano = Integer.parseInt(ctx.INT().getText());

        List<NodoExprComun> inicializacion = new ArrayList<>();
        if (ctx.listaExpr() != null) {
            for (PigParser.ExprContext e : ctx.listaExpr().expr()) {
                NodoAST nodo = visit(e);
                if (nodo instanceof NodoExprComun ne) inicializacion.add(ne);
            }
        }
        return new DeclaracionArregloP(linea(ctx), columna(ctx), tipo, nombre, tamano, inicializacion);
    }

    @Override
    public NodoAST visitListaExpr(PigParser.ListaExprContext ctx) { return null; }

    /** 'esto x : Tipo { ... }'  ->  NodoSentencia.DeclaracionStruct. */
    @Override
    public NodoAST visitStructInstancia(PigParser.StructInstanciaContext ctx) {
        String nombre = ctx.ID(0).getText();
        String tipo = ctx.ID(1).getText();

        List<NodoExprComun> inicializacion = new ArrayList<>();
        if (ctx.literalStruct() != null && ctx.literalStruct().listaExpr() != null) {
            for (PigParser.ExprContext e : ctx.literalStruct().listaExpr().expr()) {
                NodoAST nodo = visit(e);
                if (nodo instanceof NodoExprComun ne) inicializacion.add(ne);
            }
        }
        return new DeclaracionStructP(linea(ctx), columna(ctx), tipo, nombre, inicializacion);
    }

    @Override
    public NodoAST visitLiteralStruct(PigParser.LiteralStructContext ctx) { return null; }

    // SENTENCIAS
    /** Regla contenedora: delega al hijo. Detecta llamada a metodo como sentencia. */
    @Override
    public NodoAST visitSentencia(PigParser.SentenciaContext ctx) {
        if (ctx.llamadaMetodo() != null) {
            NodoExprComun llamada = (NodoExprComun) visit(ctx.llamadaMetodo());
            return new LlamadaMetodoSentenciaP(linea(ctx), columna(ctx), (LlamadaMetodo) llamada);
        }
        // Llamada a función suelta como sentencia: 'nombre(args) ;'
        if (ctx.llamadaFuncion() != null) {
            NodoExprComun llamada = (NodoExprComun) visit(ctx.llamadaFuncion());
            return new LlamadaFuncionSentenciaP(linea(ctx), columna(ctx),
                    (LlamadaFuncion) llamada);
        }
        return visit(ctx.getChild(0));
    }

    /** 'ref = expr'  ->  NodoSentencia.Asignacion. */
    @Override
    public NodoAST visitAsignacion(PigParser.AsignacionContext ctx) {
        NodoExprComun destino = (NodoExprComun) visit(ctx.referencia());
        NodoExprComun valor = (NodoExprComun) visit(ctx.expr());
        return new AsignacionP(linea(ctx), columna(ctx), destino, valor);
    }

    /** 'ref.ID'  ->  NodoExpr.AccesoAtributo. */
    @Override
    public NodoAST visitAccesoAtributo(PigParser.AccesoAtributoContext ctx) {
        NodoExprComun base = (NodoExprComun) visit(ctx.referencia());
        return new AccesoAtributo(linea(ctx), columna(ctx), base, ctx.ID().getText());
    }

    /** 'ref[expr]'  ->  NodoExpr.AccesoArray. */
    @Override
    public NodoAST visitAccesoArray(PigParser.AccesoArrayContext ctx) {
        NodoExprComun base = (NodoExprComun) visit(ctx.referencia());
        NodoExprComun indice = (NodoExprComun) visit(ctx.expr());
        return new AccesoArray(linea(ctx), columna(ctx), base, indice);
    }

    // REFERENCIAS
    /** 'ID'  ->  NodoExpr.Identificador. */
    @Override
    public NodoAST visitReferenciaBase(PigParser.ReferenciaBaseContext ctx) {
        return new Identificador(linea(ctx), columna(ctx), ctx.ID().getText());
    }

    /** 'obj.metodo(args)'  ->  NodoExpr.LlamadaMetodo. */
    @Override
    public NodoAST visitLlamadaMetodo(PigParser.LlamadaMetodoContext ctx) {
        NodoExprComun objeto = (NodoExprComun) visit(ctx.referencia());
        String nombre = ctx.ID().getText();
        List<NodoExprComun> argumentos = construirArgumentos(ctx.listaArgumentos());
        return new LlamadaMetodo(linea(ctx), columna(ctx), objeto, nombre, argumentos);
    }

    // INCREMENTO / DECREMENTO
    /** 'ref++' o 'ref--'  ->  NodoSentencia.IncrementoDecremento. */
    @Override
    public NodoAST visitIncrementoDecremento(PigParser.IncrementoDecrementoContext ctx) {
        NodoExprComun operando = (NodoExprComun) visit(ctx.referencia());
        String op = ctx.INC() != null ? "++" : "--";
        boolean prefijo = ctx.getChild(0) != ctx.referencia();
        return new IncrementoDecrementoP(linea(ctx), columna(ctx), op, operando, prefijo);
    }

    // CONDICIONAL
    /** 'si ... aliter ... aliter ...'  ->  NodoSentencia.Condicional. */
    @Override
    public NodoAST visitCondicional(PigParser.CondicionalContext ctx) {
        NodoExprComun condicion = (NodoExprComun) visit(ctx.expr());
        List<NodoSentenciaComun> cuerpoSi = construirBloque(ctx.bloqueSentencias());

        List<RamaAliterP> ramasAliter = new ArrayList<>();
        for (PigParser.RamaAliterContext r : ctx.ramaAliter()) {
            NodoExprComun condAliter = (NodoExprComun) visit(r.expr());
            List<NodoSentenciaComun> cuerpo = construirBloque(r.bloqueSentencias());
            ramasAliter.add(new RamaAliterP(linea(r), columna(r), condAliter, cuerpo));
        }

        List<NodoSentenciaComun> cuerpoAliter = null;
        if (ctx.ramaElse() != null) {
            cuerpoAliter = construirBloque(ctx.ramaElse().bloqueSentencias());
        }

        return new CondicionalP(linea(ctx), columna(ctx), condicion, cuerpoSi, ramasAliter, cuerpoAliter);
    }

    @Override
    public NodoAST visitBloqueSentencias(PigParser.BloqueSentenciasContext ctx) { return null; }

    @Override
    public NodoAST visitRamaAliter(PigParser.RamaAliterContext ctx) { return null; }


    @Override
    public NodoAST visitRamaElse(PigParser.RamaElseContext ctx) { return null;}

    // CICLOS
    /** 'dum (cond) { ... } finis'  ->  NodoSentencia.CicloDum. */
    @Override
    public NodoAST visitCicloDum(PigParser.CicloDumContext ctx) {
        NodoExprComun condicion = (NodoExprComun) visit(ctx.expr());
        List<NodoSentenciaComun> cuerpo = new ArrayList<>();
        for (PigParser.SentenciaContext s : ctx.sentencia()) {
            NodoAST nodo = visit(s);
            if (nodo instanceof NodoSentenciaComun ns) cuerpo.add(ns);
        }
        return new CicloDumP(linea(ctx), columna(ctx), condicion, cuerpo);
    }

    /** 'facere { ... } dum (cond);'  ->  NodoSentencia.CicloFacere. */
    @Override
    public NodoAST visitCicloFacere(PigParser.CicloFacereContext ctx) {
        List<NodoSentenciaComun> cuerpo = new ArrayList<>();
        for (PigParser.SentenciaContext s : ctx.sentencia()) {
            NodoAST nodo = visit(s);
            if (nodo instanceof NodoSentenciaComun ns) cuerpo.add(ns);
        }
        NodoExprComun condicion = (NodoExprComun) visit(ctx.expr());
        return new CicloFacereP(linea(ctx), columna(ctx), cuerpo, condicion);
    }

    /** 'per (init; cond; act) { ... }'  ->  NodoSentencia.CicloPer. */
    @Override
    public NodoAST visitCicloPer(PigParser.CicloPerContext ctx) {
        NodoSentenciaComun inicializacion = (NodoSentenciaComun) visit(ctx.variable());
        NodoExprComun condicion = (NodoExprComun) visit(ctx.expr());
        NodoSentenciaComun actualizacion = (NodoSentenciaComun) visit(ctx.incremento());

        List<NodoSentenciaComun> cuerpo = new ArrayList<>();
        for (PigParser.SentenciaContext s : ctx.sentencia()) {
            NodoAST nodo = visit(s);
            if (nodo instanceof NodoSentenciaComun ns) cuerpo.add(ns);
        }
        return new CicloPerP(linea(ctx), columna(ctx), inicializacion, condicion, actualizacion, cuerpo);
    }

    /** 'ref++' / 'ref--' / 'ref = expr'  ->  sentencia. */
    @Override
    public NodoAST visitIncremento(PigParser.IncrementoContext ctx) {
        NodoExprComun operando = (NodoExprComun) visit(ctx.referencia());
        if (ctx.INC() != null || ctx.DEC() != null) {
            String op = ctx.INC() != null ? "++" : "--";
            return new IncrementoDecrementoP(linea(ctx), columna(ctx), op, operando, false);
        }
        NodoExprComun valor = (NodoExprComun) visit(ctx.expr());
        return new AsignacionP(linea(ctx), columna(ctx), operando, valor);
    }

    // INTERRUPCION DE CICLO
    /** 'perge' o 'interrumpe'  ->  NodoSentencia.InterrupcionCiclo. */
    @Override
    public NodoAST visitInterrupcionCiclo(PigParser.InterrupcionCicloContext ctx) {
        String tipo = ctx.PERGE() != null ? "perge" : "interrumpe";
        return new InterrupcionCicloP(linea(ctx), columna(ctx), tipo);
    }

    // LECTURA / ESCRITURA
    /** 'var <<'  o  '<<'  ->  NodoSentencia.Lectura. */
    @Override
    public NodoAST visitLectura(PigParser.LecturaContext ctx) {
        String variable = ctx.ID() != null ? ctx.ID().getText() : null;
        return new LecturaP(linea(ctx), columna(ctx), variable);
    }

    /** '>> a >> b >> c;'  ->  NodoSentencia.Escritura. */
    @Override
    public NodoAST visitEscritura(PigParser.EscrituraContext ctx) {
        List<NodoExprComun> valores = new ArrayList<>();
        for (PigParser.ExprContext e : ctx.expr()) {
            NodoAST nodo = visit(e);
            if (nodo instanceof NodoExprComun ne) valores.add(ne);
        }
        return new EscrituraP(linea(ctx), columna(ctx), valores);
    }

    // LLAMADA A FUNCION
    /** 'nombre(args)'  ->  NodoExpr.LlamadaFuncion. */
    @Override
    public NodoAST visitLlamadaFuncion(PigParser.LlamadaFuncionContext ctx) {
        String nombre = ctx.ID().getText();
        List<NodoExprComun> argumentos = construirArgumentos(ctx.listaArgumentos());
        return new LlamadaFuncion(linea(ctx), columna(ctx), nombre, argumentos);
    }

    @Override
    public NodoAST visitListaArgumentos(PigParser.ListaArgumentosContext ctx) { return null; }

    /** 'falsus'  ->  NodoExpr.LiteralBool (false). */
    @Override
    public NodoAST visitExprFalsus(PigParser.ExprFalsusContext ctx) {
        return new LiteralBool(linea(ctx), columna(ctx), false);
    }

    /** 'x++' o 'x--'  ->  NodoExpr.IncrementoDecremento (postfijo). */
    @Override
    public NodoAST visitExprIncDecPostfijo(PigParser.ExprIncDecPostfijoContext ctx) {
        NodoExprComun operando = new Identificador(linea(ctx), columna(ctx), ctx.ID().getText());
        String op = ctx.INC() != null ? "++" : "--";
        return new IncrementoDecrementoP(linea(ctx), columna(ctx), op, operando, false);
    }

    /** 'a < b', 'a > b', 'a <= b' o 'a >= b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprRelacional(PigParser.ExprRelacionalContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), ctx.getChild(1).getText());
    }

    @Override
    public NodoAST visitExprNegacionUnaria(PigParser.ExprNegacionUnariaContext ctx) {
        NodoExprComun operando = (NodoExprComun) visit(ctx.expr());
        return new UnariaP(linea(ctx), columna(ctx), "-", operando);
    }

    // EXPRESIONES
    /** '(expr)'  ->  devuelve la expresión interna. */
    @Override
    public NodoAST visitExprParentesis(PigParser.ExprParentesisContext ctx) {
        return visit(ctx.expr());
    }

    /** '{ a, b, c }'  ->  NodoExpr.ListaLiteral. */
    @Override
    public NodoAST visitExprLiteralCompuesto(PigParser.ExprLiteralCompuestoContext ctx) {
        List<NodoExprComun> elementos = new ArrayList<>();
        if (ctx.listaExpr() != null) {
            for (PigParser.ExprContext e : ctx.listaExpr().expr()) {
                NodoAST nodo = visit(e);
                if (nodo instanceof NodoExprComun ne) elementos.add(ne);
            }
        }
        return new ListaLiteralP(linea(ctx), columna(ctx), elementos);
    }

    /** '++x' o '--x'  ->  NodoExpr.IncrementoDecremento (prefijo). */
    @Override
    public NodoAST visitExprIncDecPrefijo(PigParser.ExprIncDecPrefijoContext ctx) {
        NodoExprComun operando = new Identificador(linea(ctx), columna(ctx), ctx.ID().getText());
        String op = ctx.INC() != null ? "++" : "--";
        return new IncrementoDecrementoP(linea(ctx), columna(ctx), op, operando, true);
    }

    /** 'obj.metodo(args)'  ->  NodoExpr.LlamadaMetodo. */
    @Override
    public NodoAST visitExprLlamadaMetodo(PigParser.ExprLlamadaMetodoContext ctx) {
        NodoExprComun objeto = (NodoExprComun) visit(ctx.expr());
        String nombre = ctx.ID().getText();
        List<NodoExprComun> argumentos = construirArgumentos(ctx.listaArgumentos());
        return new LlamadaMetodo(linea(ctx), columna(ctx), objeto, nombre, argumentos);
    }

    /** Llamada a función como expresión. */
    @Override
    public NodoAST visitExprLlamada(PigParser.ExprLlamadaContext ctx) {
        return visit(ctx.llamadaFuncion());
    }

    /** 'a + b' o 'a - b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprSumaResta(PigParser.ExprSumaRestaContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), ctx.getChild(1).getText());
    }

    /** 'a || b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprOr(PigParser.ExprOrContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), "||");
    }

    @Override
    public NodoAST visitExprNulo(PigParser.ExprNuloContext ctx) {
        return new LiteralNuloP(linea(ctx), columna(ctx));
    }

    /** Texto  ->  NodoExpr.LiteralTexto. */
    @Override
    public NodoAST visitExprTexto(PigParser.ExprTextoContext ctx) {
        String texto = ctx.STRING().getText();
        return new LiteralCadena(linea(ctx), columna(ctx), texto.substring(1, texto.length() - 1));
    }

    /** Entero  ->  NodoExpr.LiteralEntero. */
    @Override
    public NodoAST visitExprEntero(PigParser.ExprEnteroContext ctx) {
        return new LiteralEntero(linea(ctx), columna(ctx), Integer.parseInt(ctx.INT().getText()));
    }

    /** 'a == b' o 'a != b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprIgualdad(PigParser.ExprIgualdadContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), ctx.getChild(1).getText());
    }

    /** 'a && b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprAnd(PigParser.ExprAndContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), "&&");
    }

    /** 'verum'  ->  NodoExpr.LiteralBool (true). */
    @Override
    public NodoAST visitExprVerum(PigParser.ExprVerumContext ctx) {
        return new LiteralBool(linea(ctx), columna(ctx), true);
    }

    /** Referencia como expresión. */
    @Override
    public NodoAST visitExprReferencia(PigParser.ExprReferenciaContext ctx) {
        return visit(ctx.referencia());
    }

    /** 'a * b' o 'a / b'  ->  NodoExpr.Binaria. */
    @Override
    public NodoAST visitExprMulDiv(PigParser.ExprMulDivContext ctx) {
        return construirBinaria(ctx, ctx.expr(0), ctx.expr(1), ctx.getChild(1).getText());
    }

    /** Caracter  ->  NodoExpr.LiteralCaracter. */
    @Override
    public NodoAST visitExprCaracter(PigParser.ExprCaracterContext ctx) {
        String texto = ctx.CHAR().getText();
        return new LiteralCaracter(linea(ctx), columna(ctx), texto.charAt(1));
    }

    /** 'novus Clase(args)'  ->  NodoExpr.InstanciaObjeto. */
    @Override
    public NodoAST visitExprInstanciaObjeto(PigParser.ExprInstanciaObjetoContext ctx) {
        //   novus Persona(...)          -> [Persona]
        //   novus Persona(...) : Persona -> [Persona, Persona]
        String tipoClase = ctx.ID(0).getText();
        String tipoDeclarado = ctx.ID().size() > 1 ? ctx.ID(1).getText() : null;

        List<NodoExprComun> argumentos = construirArgumentos(ctx.listaArgumentos());
        return new InstanciaObjetoP(linea(ctx), columna(ctx), tipoClase, argumentos, tipoDeclarado);
    }

    /** Decimal  ->  NodoExpr.LiteralDecimal. */
    @Override
    public NodoAST visitExprDecimal(PigParser.ExprDecimalContext ctx) {
        return new LiteralDecimal(linea(ctx), columna(ctx), Double.parseDouble(ctx.FLOAT().getText()));
    }

    // HELPERS

    /** Convierte los argumentos del parser en lista de expresiones. */
    private List<NodoExprComun> construirArgumentos(PigParser.ListaArgumentosContext ctx) {
        List<NodoExprComun> argumentos = new ArrayList<>();
        if (ctx == null) return argumentos;
        for (PigParser.ExprContext e : ctx.expr()) {
            NodoAST nodo = visit(e);
            if (nodo instanceof NodoExprComun ne) argumentos.add(ne);
        }
        return argumentos;
    }

    /** Construye un NodoExpr.Binaria a partir de dos subexpresiones. */
    private NodoExprComun construirBinaria(org.antlr.v4.runtime.ParserRuleContext ctx,
                                      PigParser.ExprContext izqCtx,
                                      PigParser.ExprContext derCtx,
                                      String operador) {
        NodoExprComun izq = (NodoExprComun) visit(izqCtx);
        NodoExprComun der = (NodoExprComun) visit(derCtx);
        return new Binaria(linea(ctx), columna(ctx), operador, izq, der);
    }

    /** Convierte las sentencias de un bloque en lista de nodos. */
    private List<NodoSentenciaComun> construirBloque(PigParser.BloqueSentenciasContext ctx) {
        List<NodoSentenciaComun> cuerpo = new ArrayList<>();
        if (ctx == null) return cuerpo;
        for (PigParser.SentenciaContext s : ctx.sentencia()) {
            NodoAST nodo = visit(s);
            if (nodo instanceof NodoSentenciaComun ns) cuerpo.add(ns);
        }
        return cuerpo;
    }
    private int linea(org.antlr.v4.runtime.ParserRuleContext ctx) { return ctx.getStart().getLine(); }

    private int columna(org.antlr.v4.runtime.ParserRuleContext ctx) { return ctx.getStart().getCharPositionInLine(); }
}
