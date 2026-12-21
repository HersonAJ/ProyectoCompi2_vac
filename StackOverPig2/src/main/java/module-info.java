module StackOverPig2 {
    requires javafx.controls;
    requires org.fxmisc.richtext;
    requires org.antlr.antlr4.runtime;

    exports com.example.y.analizador.gramatica;
    exports com.example.piglatin.analizador.gramatica;
    exports com.example.zetariano.analizador.gramatica;

    exports com.example.stack_over_pig2.Y.ast.nodos;
    exports com.example.stack_over_pig2.Y.ast.nodos.expr;
    exports com.example.stack_over_pig2.Y.ast.nodos.sentencias;
    exports com.example.stack_over_pig2.Y.semantica.tabla_tipos;

    exports com.example.stack_over_pig2.zetariano.ast.nodos;
    exports com.example.stack_over_pig2.zetariano.ast.nodos.sentencias;
    exports com.example.stack_over_pig2.zetariano.semantica.tabla_tipos;

    exports com.example.stack_over_pig2.piglatin.ast.nodos;
    exports com.example.stack_over_pig2.piglatin.ast.nodos.expr;
    exports com.example.stack_over_pig2.piglatin.ast.nodos.sentencias;
    exports com.example.stack_over_pig2.piglatin.semantica.tabla_tipos;

    exports com.example.stack_over_pig2.comun.expr;
    exports com.example.stack_over_pig2.c3d;
    exports com.example.stack_over_pig2.comun.c3d.programa;
    exports com.example.stack_over_pig2.comun.c3d.cuartetas;
    exports com.example.stack_over_pig2.piglatin.semantica.tabla_simbolos;

    exports com.example.stack_over_pig2.comun.semantica;


    opens com.example.stack_over_pig2.zetariano.semantica.tabla_tipos to org.junit.platform.commons;
    opens com.example.stack_over_pig2.ui;

    exports com.example.stack_over_pig2.ui;
}