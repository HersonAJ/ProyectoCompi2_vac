package com.example.stack_over_pig2.ui;

import javafx.geometry.Orientation;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

import java.io.File;

public class VentanaPrincipal {

    private final BorderPane raiz;
    private final Stage stage;
    private final MenuPrincipal menu;
    private final PanelEditores panelEditores;
    private final PanelSalida panelSalida;
    private final TreeView<File> arbol;

    public VentanaPrincipal(Stage stage) {
        this.stage = stage;
        this.raiz = new BorderPane();

        // 1) Primero crea los paneles
        panelEditores = new PanelEditores();
        panelSalida = new PanelSalida();

        // 2) Ahora sí, el menú puede capturarlos sin problema
        menu = new MenuPrincipal(stage);
        menu.onAnalizar = () -> panelSalida.imprimirConsola(">> Analizar");
        menu.onCompilar = () -> panelSalida.imprimirConsola(">> Compilar");
        menu.onNuevoArchivo = () -> panelEditores.nuevoArchivoVacio("nuevo.y");
        menu.onSalir = stage::close;
        raiz.setTop(menu.getBarra());

        // 3) Árbol
        arbol = new TreeView<>();
        arbol.setPrefWidth(240);
        TreeItem<File> raizArbol = new TreeItem<>(new File(""));
        raizArbol.setExpanded(true);
        arbol.setRoot(raizArbol);
        raiz.setLeft(arbol);

        // 4) Split central
        SplitPane splitCentral = new SplitPane(panelEditores, panelSalida);
        splitCentral.setOrientation(Orientation.VERTICAL);
        splitCentral.setDividerPositions(0.7);
        raiz.setCenter(splitCentral);

        // 5) Barra de estado
        Label barraEstado = new Label("");
        barraEstado.setMaxWidth(Double.MAX_VALUE);
        barraEstado.setStyle("-fx-padding: 4 8 4 8; -fx-background-color: #e0e0e0;");
        raiz.setBottom(barraEstado);

        panelSalida.imprimirConsola("");
    }

    public BorderPane getRaiz() { return raiz; }
    public PanelSalida getPanelSalida() { return panelSalida; }
    public PanelEditores getPanelEditores() { return panelEditores; }

    private static Region placeholder(String texto) {
        Label l = new Label(texto);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setMaxHeight(Double.MAX_VALUE);
        l.setStyle("-fx-alignment: center; -fx-text-fill: #888; -fx-border-color: #ccc;");
        return l;
    }
}