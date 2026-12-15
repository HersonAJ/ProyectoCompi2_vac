package com.example.stack_over_pig2.ui;

import javafx.geometry.Orientation;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;

public class VentanaPrincipal {

    private final BorderPane raiz;
    private final Stage stage;
    private final MenuPrincipal menu;
    private final PanelEditores panelEditores;
    private final PanelSalida panelSalida;
    private final ArbolTrabajo arbol;

    public VentanaPrincipal(Stage stage) {
        this.stage = stage;
        this.raiz = new BorderPane();

        panelEditores = new PanelEditores();
        panelSalida = new PanelSalida();

        menu = new MenuPrincipal(stage);
        menu.onAnalizar = () -> panelSalida.imprimirConsola(">> Analizar");
        menu.onCompilar = () -> panelSalida.imprimirConsola(">> Compilar");
        menu.onNuevoArchivo = () -> panelEditores.nuevoArchivoVacio("nuevo.y");
        menu.onAbrirCarpeta = this::accionAbrirCarpeta;   // <-- nuevo
        menu.onSalir = stage::close;
        raiz.setTop(menu.getBarra());

        arbol = new ArbolTrabajo();
        arbol.setPrefWidth(240);
        raiz.setLeft(arbol);

        SplitPane splitCentral = new SplitPane(panelEditores, panelSalida);
        splitCentral.setOrientation(Orientation.VERTICAL);
        splitCentral.setDividerPositions(0.7);
        raiz.setCenter(splitCentral);

        Label barraEstado = new Label("");
        barraEstado.setMaxWidth(Double.MAX_VALUE);
        barraEstado.setStyle("-fx-padding: 4 8 4 8; -fx-background-color: #e0e0e0;");
        raiz.setBottom(barraEstado);

        panelSalida.imprimirConsola("");
    }

    private void accionAbrirCarpeta() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Abrir carpeta del proyecto");
        File carpeta = chooser.showDialog(stage);
        if (carpeta != null) {
            arbol.abrirCarpeta(carpeta);
        }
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