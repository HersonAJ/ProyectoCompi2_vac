package com.example.stack_over_pig2.zetariano.service;

import com.example.stack_over_pig2.Y.semantica.error.ErrorPosicional;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoAST;
import com.example.stack_over_pig2.zetariano.ast.Builder.ASTBuilderZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoProgramaZ;
import com.example.stack_over_pig2.zetariano.semantica.ValidadorSemanticoZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.DefinicionClaseExterna;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.TablaSimbolosZ;
import com.example.zetariano.analizador.gramatica.ZLexer;
import com.example.zetariano.analizador.gramatica.ZParser;
import org.antlr.v4.runtime.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
public class ServicioCompilacionZ {

    public ResultadoCompilacionZ analizar(String codigoFuente) {
        return analizar(codigoFuente, Map.of());
    }

    public ResultadoCompilacionZ analizar(String codigoFuente,
                                          Map<String, DefinicionClaseExterna> externas) {
        if (codigoFuente == null || codigoFuente.trim().isEmpty()) {
            return new ResultadoCompilacionZ(
                    false, null, null, null,
                    List.of(), List.of(), List.of(),
                    List.of("El código está vacío"));
        }
        try {
            return analizarInterno(codigoFuente, externas);
        } catch (StackOverflowError soe) {
            return new ResultadoCompilacionZ(
                    false, null, null, null,
                    List.of(), List.of(), List.of(),
                    List.of("El código produjo una estructura demasiado profunda o inválida."));
        } catch (Exception e) {
            return new ResultadoCompilacionZ(
                    false, null, null, null,
                    List.of(), List.of(), List.of(),
                    List.of("Error interno inesperado: " + e.getMessage()));
        }
    }

    private ResultadoCompilacionZ analizarInterno(String codigoFuente,
                                                  Map<String, DefinicionClaseExterna> externas) {
        // 1. LEXER
        List<ErrorPosicional> erroresLexicos = new ArrayList<>();
        ZLexer lexer = new ZLexer(CharStreams.fromString(codigoFuente));
        lexer.removeErrorListeners();
        lexer.addErrorListener(new BaseErrorListener() {
            @Override public void syntaxError(Recognizer<?, ?> r, Object s,
                                              int l, int c, String m, RecognitionException e) {
                erroresLexicos.add(new ErrorPosicional(l, c, m));
            }
        });
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();
        if (!erroresLexicos.isEmpty()) {
            return new ResultadoCompilacionZ(false, null, codigoFuente, null,
                    erroresLexicos, List.of(), List.of(), List.of());
        }

        // 2. PARSER
        ZParser parser = new ZParser(tokens);
        List<ErrorPosicional> erroresSintacticos = new ArrayList<>();
        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override public void syntaxError(Recognizer<?, ?> r, Object s,
                                              int l, int c, String m, RecognitionException e) {
                erroresSintacticos.add(new ErrorPosicional(l, c, m));
            }
        });
        parser.setErrorHandler(new DefaultErrorStrategy());

        ParserRuleContext tree;
        try {
            tree = parser.programa();
        } catch (RecognitionException re) {
            erroresSintacticos.add(new ErrorPosicional(-1, -1,
                    "Error sintactico no recuperable: " + re.getMessage()));
            tree = null;
        }
        if (!erroresSintacticos.isEmpty() || tree == null) {
            return new ResultadoCompilacionZ(false, null, codigoFuente, null,
                    List.of(), erroresSintacticos, List.of(), List.of());
        }

        // 3. AST
        NodoProgramaZ programa;
        try {
            ASTBuilderZ builder = new ASTBuilderZ();
            NodoAST nodo = builder.visit(tree);
            programa = (nodo instanceof NodoProgramaZ np) ? np : null;
        } catch (Exception e) {
            return new ResultadoCompilacionZ(false, null, codigoFuente, null,
                    List.of(), List.of(), List.of(),
                    List.of("Error al construir el AST: " + e.getMessage()));
        }
        if (programa == null) {
            return new ResultadoCompilacionZ(false, null, codigoFuente, null,
                    List.of(), List.of(), List.of(),
                    List.of("El AST resultante es nulo"));
        }

        // 4. SEMANTICA (simplificada: sin paquete)
        ValidadorSemanticoZ validador = new ValidadorSemanticoZ();
        List<ErrorSemantico> erroresSemanticos;
        try {
            erroresSemanticos = validador.analizar(programa, externas);
        } catch (Exception e) {
            return new ResultadoCompilacionZ(false, programa, codigoFuente, null,
                    List.of(), List.of(), List.of(),
                    List.of("Error en validacion semantica: " + e.getMessage()));
        }

        TablaSimbolosZ tabla = validador.getTabla();
        boolean exitoso = erroresSemanticos.isEmpty();

        return new ResultadoCompilacionZ(
                exitoso,
                programa,
                codigoFuente,
                tabla,
                List.of(),
                List.of(),
                erroresSemanticos,
                List.of());
    }
}