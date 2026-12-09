module StackOverPig2 {
    requires javafx.controls;
    requires org.antlr.antlr4.runtime;

    exports com.example.y.ast.nodos;
    exports com.example.y.ast.nodos.expr;
    exports com.example.y.ast.nodos.sentencias;

    exports com.example.ui;
}