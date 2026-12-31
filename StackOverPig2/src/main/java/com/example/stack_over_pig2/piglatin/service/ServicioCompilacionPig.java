package com.example.stack_over_pig2.piglatin.service;

import com.example.piglatin.analizador.gramatica.PigLexer;
import com.example.piglatin.analizador.gramatica.PigParser;
import com.example.stack_over_pig2.Y.semantica.error.ErrorPosicional;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.c3d.GeneradorCuartetas;
import com.example.stack_over_pig2.comun.ErrorArchivo;
import com.example.stack_over_pig2.comun.NodoAST;
import com.example.stack_over_pig2.comun.c3d.emisor.EmisorC;
import com.example.stack_over_pig2.comun.c3d.emisor.EmisorC2;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.EmisorRiscV;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import com.example.stack_over_pig2.piglatin.ast.Builder.ASTBuilderPig;
import com.example.stack_over_pig2.piglatin.ast.nodos.NodoProgramaP;
import com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos.TablaSimbolosPig;
import com.example.stack_over_pig2.piglatin.semantica.tabla_tipos.TablaTiposPig;
import com.example.stack_over_pig2.piglatin.semantica.validadores.ValidadorSemanticoPig;
import org.antlr.v4.runtime.*;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ServicioCompilacionPig {

    public ResultadoCompilacionPig analizar(String codigoFuente, Path carpetaRaiz) {
        if (codigoFuente == null || codigoFuente.trim().isEmpty()) {
            return new ResultadoCompilacionPig(
                    false, null,
                    null, null,
                    List.of(), List.of(), List.of(),
                    List.of("El código está vacío"),
                    null, null,
                    null, null
            );
        }
        try {
            return analizarInterno(codigoFuente, carpetaRaiz);
        } catch (StackOverflowError soe) {
            return new ResultadoCompilacionPig(
                    false, null,
                    null, null,
                    List.of(), List.of(), List.of(),
                    List.of("Estructura demasiado profunda o inválida."),
                    null, null,
                    null, null
            );
        } catch (Exception e) {
            return new ResultadoCompilacionPig(
                    false, null,
                    null, null,
                    List.of(), List.of(), List.of(),
                    List.of("Error interno inesperado: " + e.getMessage()),
                    null, null,
                    null, null
            );
        }
    }

    private ResultadoCompilacionPig analizarInterno(String codigoFuente, Path carpetaRaiz) {

        // 1. LEXER
        List<ErrorPosicional> erroresLexicos = new ArrayList<>();
        PigLexer lexer = new PigLexer(CharStreams.fromString(codigoFuente));
        lexer.removeErrorListeners();
        lexer.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                    int line, int charPositionInLine, String msg,
                                    RecognitionException e) {
                erroresLexicos.add(new ErrorPosicional(line, charPositionInLine, msg));
            }
        });
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        tokens.fill();
        if (!erroresLexicos.isEmpty()) {
            return new ResultadoCompilacionPig(
                    false, null,
                    null, null,
                    erroresLexicos, List.of(), List.of(), List.of(),
                    null, null,
                    null, null
            );
        }

        // 2. PARSER
        PigParser parser = new PigParser(tokens);
        List<ErrorPosicional> erroresSintacticos = new ArrayList<>();
        parser.removeErrorListeners();
        parser.addErrorListener(new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                    int line, int charPositionInLine, String msg,
                                    RecognitionException e) {
                erroresSintacticos.add(new ErrorPosicional(line, charPositionInLine, msg));
            }
        });
        parser.setErrorHandler(new DefaultErrorStrategy());
        ParserRuleContext tree = null;
        try {
            tree = parser.programa();
        } catch (RecognitionException re) {
            erroresSintacticos.add(new ErrorPosicional(-1, -1,
                    "Error sintáctico no recuperable: " + re.getMessage()));
        }
        if (!erroresSintacticos.isEmpty()) {
            return new ResultadoCompilacionPig(
                    false, null,
                    null, null,
                    List.of(), erroresSintacticos, List.of(), List.of(),
                    null, null,
                    null, null
            );
        }

        // 3. AST
        NodoProgramaP programa;
        try {
            ASTBuilderPig builder = new ASTBuilderPig();
            NodoAST nodo = builder.visit(tree);
            programa = (nodo instanceof NodoProgramaP np) ? np : null;
        } catch (Exception e) {
            return new ResultadoCompilacionPig(
                    false, null,
                    null, null,
                    List.of(), List.of(), List.of(),
                    List.of("Error al construir el AST: " + e.getMessage()),
                    null, null,
                    null, null
            );
        }
        if (programa == null) {
            return new ResultadoCompilacionPig(
                    false, null,
                    null, null,
                    List.of(), List.of(), List.of(),
                    List.of("El AST resultante es nulo"),
                    null, null,
                    null, null
            );
        }

        // 4. VALIDACIÓN SEMÁNTICA
        List<ErrorSemantico> erroresSemanticos = new ArrayList<>();
        TablaSimbolosPig tablaSimbolos = null;
        TablaTiposPig tablaTipos = null;
        ValidadorSemanticoPig validador = null;
        try {
            validador = new ValidadorSemanticoPig(carpetaRaiz);
            erroresSemanticos = validador.analizar(programa);
            tablaSimbolos = validador.getTabla();
            tablaTipos = validador.getTablaTipos();
        } catch (Exception e) {
            //se conservan los errores recolectados antes de la excepción
            boolean hayImportador = validador != null && validador.getImportaciones() != null;
            return new ResultadoCompilacionPig(
                    false, programa,
                    null, null,
                    List.of(), List.of(),
                    validador != null ? validador.getErrores() : List.of(),
                    List.of("Error en validación semántica: " + e.getMessage()),
                    null, null,
                    null, null
            ).conErroresImportados(hayImportador ? validador.getImportaciones().getErrores() : List.of());
        }

        List<ErrorArchivo> importados = validador.getImportaciones().getErrores();
        boolean exitoso = erroresSemanticos.isEmpty() && importados.isEmpty();

        // 5. GENERAR CUARTETAS Y C
        ProgramaC3D programaC3D = null;
        String codigoC = null;
        String codigoRisc = null;
        if (exitoso) {
            try {
                programaC3D = new GeneradorCuartetas().generar(
                        programa,
                        validador.getTabla(),
                        validador.getImportaciones().getProgramasY(),
                        validador.getImportaciones().getClasesZ()
                );
                //codigoC = new EmisorC().emitir(programaC3D);
                codigoC = new EmisorC2().emitir(programaC3D);
                //codigoRisc = new EmisorRiscV().emitir(programaC3D);
               // System.out.println(codigoRisc);
            } catch (Exception e) {
                return new ResultadoCompilacionPig(
                        false, programa,
                        tablaSimbolos, tablaTipos,
                        List.of(), List.of(), List.of(),
                        List.of("Error al generar cuartetas: " + e.getMessage()),
                        null, null,
                        null, null
                );
            }
        }

        return new ResultadoCompilacionPig(
                exitoso,
                programa,
                tablaSimbolos,
                tablaTipos,
                List.of(),
                List.of(),
                erroresSemanticos,
                List.of(),
                //codigoRisc,
                null,
                null,
                programaC3D,
                codigoC
        ).conErroresImportados(importados);
    }
}