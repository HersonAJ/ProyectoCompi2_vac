package com.example.stack_over_pig2.ui;

import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Panel simple para mostrar el código C generado por el EmisorC.
 * Incluye un botón para guardarlo como archivo .c.
 */
public class PanelCodigoC extends BorderPane {

    private final TextArea txtCodigo;
    private final Button btnGuardar;

    public PanelCodigoC() {
        txtCodigo = crearAreaTerminal();
        btnGuardar = crearBotonGuardar();

        ToolBar barra = new ToolBar(btnGuardar);
        barra.setStyle("-fx-background-color: #252526; -fx-border-color: transparent;");

        setTop(barra);
        setCenter(txtCodigo);
    }

    private TextArea crearAreaTerminal() {
        TextArea area = new TextArea();
        area.setEditable(false);
        area.setWrapText(false);
        area.setFont(Font.font("Consolas", 13));
        area.setPromptText("Aún no hay código C generado.");

        area.setStyle(
                "-fx-control-inner-background: #1e1e1e;" +
                        "-fx-background-color: #1e1e1e;" +
                        "-fx-text-fill: #d4d4d4;" +
                        "-fx-prompt-text-fill: #888888;" +
                        "-fx-highlight-fill: #264f78;" +
                        "-fx-highlight-text-fill: #ffffff;" +
                        "-fx-border-color: transparent;" +
                        "-fx-focus-color: transparent;" +
                        "-fx-faint-focus-color: transparent;"
        );

        Runnable aplicarEstilos = () -> {
            area.lookupAll(".content").forEach(n -> n.setStyle("-fx-background-color: #1e1e1e;"));
            area.lookupAll(".text").forEach(n -> n.setStyle("-fx-fill: #d4d4d4;"));
            area.lookupAll(".scroll-pane").forEach(n -> n.setStyle("-fx-background-color: #1e1e1e;"));
            area.lookupAll(".viewport").forEach(n -> n.setStyle("-fx-background-color: #1e1e1e;"));
        };

        area.skinProperty().addListener((obs, viejo, nuevo) -> aplicarEstilos.run());
        area.sceneProperty().addListener((obs, vieja, nueva) -> {
            if (nueva != null) javafx.application.Platform.runLater(aplicarEstilos);
        });

        return area;
    }

    private Button crearBotonGuardar() {
        Button btn = new Button("Guardar como...");
        btn.setStyle(
                "-fx-background-color: #388E3C;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 3;" +
                        "-fx-border-radius: 3;" +
                        "-fx-padding: 4 12 4 12;" +
                        "-fx-cursor: hand;" +
                        "-fx-focus-color: transparent;" +
                        "-fx-faint-focus-color: transparent;"
        );
        btn.setOnAction(e -> guardarComo());
        return btn;
    }

    private void guardarComo() {
        String codigo = txtCodigo.getText();
        if (codigo == null || codigo.isEmpty()) {
            return; // no hay nada que guardar
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar código C como...");
        fileChooser.setInitialFileName("programa.c");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Archivos C (*.c)", "*.c"),
                new FileChooser.ExtensionFilter("Todos los archivos", "*.*")
        );

        Window ventana = getScene() != null ? getScene().getWindow() : null;
        File destino = fileChooser.showSaveDialog(ventana);
        if (destino == null) return;

        // Si el usuario no puso extensión, añadir .c
        String ruta = destino.getAbsolutePath();
        if (!ruta.toLowerCase().endsWith(".c")) {
            destino = new File(ruta + ".c");
        }

        try {
            Files.writeString(destino.toPath(), codigo, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            // No hay consola aquí; el error se puede ver en el log de JavaFX si se lanza.
            // Si prefieres mostrarlo en el panel de errores, dímelo y lo conectamos.
            ex.printStackTrace();
        }
    }

    /** Muestra el código C generado. null o vacío limpia el área. */
    public void setCodigo(String codigo) {
        txtCodigo.setText(codigo == null ? "" : codigo);
        txtCodigo.positionCaret(0);
    }

    public String getCodigo() {
        return txtCodigo.getText();
    }

    public void limpiar() {
        txtCodigo.clear();
    }
}