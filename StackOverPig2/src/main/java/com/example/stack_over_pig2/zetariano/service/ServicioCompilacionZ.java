package com.example.stack_over_pig2.zetariano.service;

import com.example.stack_over_pig2.Y.semantica.error.ErrorPosicional;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoAST;
import com.example.stack_over_pig2.zetariano.ast.Builder.ASTBuilderZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoProgramaZ;
import com.example.stack_over_pig2.zetariano.semantica.UbicacionArchivoZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.DefinicionClaseExterna;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.TablaSimbolosZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_tipos.TablaTiposZ;
import com.example.stack_over_pig2.zetariano.semantica.validadores.ValidadorSemanticoZ;
import com.example.zetariano.analizador.gramatica.ZLexer;
import com.example.zetariano.analizador.gramatica.ZParser;
import org.antlr.v4.runtime.*;

import java.util.*;

public class ServicioCompilacionZ {

    public ResultadoCompilacionZ analizar(String codigoFuente) {
        return analizar(codigoFuente, Map.of(), null);
    }

    public ResultadoCompilacionZ analizar(String codigoFuente, Map<String, DefinicionClaseExterna> externas) {
        return analizar(codigoFuente, externas, null);
    }

    public ResultadoCompilacionZ analizar(String codigoFuente, Map<String, DefinicionClaseExterna> externas,
                                          UbicacionArchivoZ ubicacion) {
        if (codigoFuente == null || codigoFuente.trim().isEmpty()) {
            return error(null, null, List.of("El codigo esta vacio"));
        }
        try {
            return analizarInterno(codigoFuente, externas, ubicacion);
        } catch (StackOverflowError soe) {
            return error(null, null, List.of("El codigo produjo una estructura demasiado profunda o invalida."));
        } catch (Exception e) {
            return error(null, null, List.of("Error interno inesperado: " + e.getMessage()));
        }
    }

    /** Lexer + parser + AST, sin semantica. Vacio si algo falla. Lo usa el cargador de clases. */
    public Optional<NodoProgramaZ> parsear(String codigoFuente) {
        try {
            ZLexer lexer = new ZLexer(CharStreams.fromString(codigoFuente));
            lexer.removeErrorListeners();
            CommonTokenStream tokens = new CommonTokenStream(lexer);
            ZParser parser = new ZParser(tokens);
            parser.removeErrorListeners();
            ParserRuleContext tree = parser.programa();
            if (parser.getNumberOfSyntaxErrors() > 0) return Optional.empty();
            NodoAST nodo = new ASTBuilderZ().visit(tree);
            return nodo instanceof NodoProgramaZ np ? Optional.of(np) : Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private ResultadoCompilacionZ analizarInterno(String codigoFuente, Map<String, DefinicionClaseExterna> externas,
                                                  UbicacionArchivoZ ubicacion) {
        // 1. LEXER
        List<ErrorPosicional> erroresLexicos = new ArrayList<>();
        ZLexer lexer = new ZLexer(CharStreams.fromString(codigoFuente));
        lexer.removeErrorListeners();
        lexer.addErrorListener(new BaseErrorListener() {
            @Override public void syntaxError(Recognizer<?, ?> r, Object s, int l, int c, String m, RecognitionException e) {
                erroresLexicos.add(new ErrorPosicional(l, c, m));
            }
        });
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();
        if (!erroresLexicos.isEmpty()) {
            return new ResultadoCompilacionZ(false, null, codigoFuente, null, null,
                    erroresLexicos, List.of(), List.of(), List.of());
        }

        // 2. PARSER
        ZParser parser = new ZParser(tokens);
        List<ErrorPosicional> erroresSintacticos = new ArrayList<>();
        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override public void syntaxError(Recognizer<?, ?> r, Object s, int l, int c, String m, RecognitionException e) {
                erroresSintacticos.add(new ErrorPosicional(l, c, m));
            }
        });
        parser.setErrorHandler(new DefaultErrorStrategy());

        ParserRuleContext tree;
        try {
            tree = parser.programa();
        } catch (RecognitionException re) {
            erroresSintacticos.add(new ErrorPosicional(-1, -1, "Error sintactico no recuperable: " + re.getMessage()));
            tree = null;
        }
        if (!erroresSintacticos.isEmpty() || tree == null) {
            return new ResultadoCompilacionZ(false, null, codigoFuente, null, null,
                    List.of(), erroresSintacticos, List.of(), List.of());
        }

        // 3. AST
        NodoProgramaZ programa;
        try {
            NodoAST nodo = new ASTBuilderZ().visit(tree);
            programa = (nodo instanceof NodoProgramaZ np) ? np : null;
        } catch (Exception e) {
            return error(null, codigoFuente, List.of("Error al construir el AST: " + e.getMessage()));
        }
        if (programa == null) {
            return error(null, codigoFuente, List.of("El AST resultante es nulo"));
        }

        // 4. CLASES VISIBLES (mismo paquete, imports y superclases) + las que ya venian en 'externas'
        Map<String, DefinicionClaseExterna> todas = new LinkedHashMap<>(externas == null ? Map.of() : externas);
        if (ubicacion != null) {
            new CargadorClasesExternasZ(this, ubicacion.carpetaRaiz())
                    .cargar(programa, ubicacion).forEach(todas::putIfAbsent);
        }

        // 5. SEMANTICA
        ValidadorSemanticoZ validador = new ValidadorSemanticoZ();
        List<ErrorSemantico> erroresSemanticos;
        try {
            erroresSemanticos = validador.analizar(programa, todas, ubicacion);
        } catch (Exception e) {
            return error(programa, codigoFuente, List.of("Error en validacion semantica: " + e.getMessage()));
        }

        TablaSimbolosZ tabla = validador.getTabla();
        TablaTiposZ tablaTipos = validador.getTablaTipos();
        return new ResultadoCompilacionZ(erroresSemanticos.isEmpty(), programa, codigoFuente, tabla, tablaTipos,
                List.of(), List.of(), erroresSemanticos, List.of());
    }

    private ResultadoCompilacionZ error(NodoProgramaZ programa, String codigo, List<String> mensajes) {
        return new ResultadoCompilacionZ(false, programa, codigo, null, null,
                List.of(), List.of(), List.of(), mensajes);
    }
}