package com.example.stack_over_pig2.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class MenuPrincipal {

    private final HBox barra;

    public Runnable onNuevoArchivo;
    public Runnable onAbrirArchivo;
    public Runnable onAbrirCarpeta;
    public Runnable onGuardar;
    public Runnable onGuardarComo;
    public Runnable onSalir;
    public Runnable onAnalizar;
    public Runnable onCompilar;

    public MenuPrincipal(Stage stage) {
        barra = new HBox(8);
        barra.setStyle("-fx-background-color: #f5f5f5; -fx-padding: 4; -fx-alignment: center-left;");

        Menu archivo = new Menu("Archivo");
        archivo.getItems().addAll(
                item("Nuevo archivo",         () -> ejecutar(onNuevoArchivo)),
                item("Abrir archivo...",      () -> ejecutar(onAbrirArchivo)),
                item("Abrir carpeta...",      () -> ejecutar(onAbrirCarpeta)),
                new SeparatorMenuItem(),
                item("Guardar",               () -> ejecutar(onGuardar)),
                item("Guardar como...",       () -> ejecutar(onGuardarComo)),
                new SeparatorMenuItem(),
                item("Salir",                 () -> {
                    if (onSalir != null) onSalir.run();
                    else stage.close();
                })
        );

        MenuBar menuBar = new MenuBar(archivo);
        menuBar.setStyle("-fx-background-color: transparent;");

        Button btnAnalizar = new Button("Analizar");
        btnAnalizar.setOnAction(e -> ejecutar(onAnalizar));
        btnAnalizar.setStyle(estiloBoton("#1976D2"));

        Button btnCompilar = new Button("Compilar");
        btnCompilar.setOnAction(e -> ejecutar(onCompilar));
        btnCompilar.setStyle(estiloBoton("#388E3C"));

        barra.getChildren().addAll(menuBar, btnAnalizar, btnCompilar);
    }

    public HBox getBarra() { return barra; }

    private void ejecutar(Runnable r) { if (r != null) r.run(); }

    private static MenuItem item(String texto, Runnable accion) {
        MenuItem mi = new MenuItem(texto);
        if (accion != null) mi.setOnAction(e -> accion.run());
        return mi;
    }

    private static String estiloBoton(String colorBase) {
        return "-fx-background-color: " + colorBase + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 4;" +
                "-fx-padding: 6 16 6 16;" +
                "-fx-cursor: hand;";
    }
}