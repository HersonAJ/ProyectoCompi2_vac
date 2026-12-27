package com.example.stack_over_pig2.ui;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Orientation;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Semaphore;

/**
 * Panel para mostrar el código C generado por el EmisorC.
 * Permite guardarlo como .c, compilarlo con gcc y ejecutar el binario dentro de la app.
 * Recuerda la última ruta guardada: "Compilar" la reutiliza si existe; si no, pregunta.
 */
public class PanelCodigoC extends BorderPane {

    private final TextArea txtCodigo;
    private final Button btnGuardar;
    private final Button btnCompilar;
    private static final int MAX_SALIDA = 100_000;
    private final Button btnEjecutar;
    private final Button btnDetener;
    private final TextArea txtSalida;
    private final TextField txtEntrada;
    private Path ejecutableCompilado;
    private Process proceso;

    /** Última ruta donde se guardó el .c (compartida por "Guardar como..." y "Compilar"). */
    private Path ultimaRutaGuardada;

    public PanelCodigoC() {
        txtCodigo = crearAreaTerminal("Aún no hay código C generado.");
        btnGuardar = crearBoton("Guardar como...", "#388E3C");
        btnCompilar = crearBoton("Compilar", "#1976D2");
        // CAMBIO
        btnEjecutar = crearBoton("Ejecutar", "#F57C00");
        btnDetener = crearBoton("Detener", "#C62828");
        btnEjecutar.setDisable(true);
        btnDetener.setDisable(true);

        txtSalida = crearAreaTerminal("Salida del programa.");
        txtEntrada = new TextField();
        txtEntrada.setPromptText("Escribe una entrada y presiona Enter");
        txtEntrada.setDisable(true);

        btnGuardar.setOnAction(e -> guardarComo());
        btnCompilar.setOnAction(e -> compilar());
        btnEjecutar.setOnAction(e -> ejecutar());
        btnDetener.setOnAction(e -> detener());
        txtEntrada.setOnAction(e -> enviarEntrada());

        ToolBar barra = new ToolBar(btnGuardar, btnCompilar, btnEjecutar, btnDetener);
        barra.setStyle("-fx-background-color: #252526; -fx-border-color: transparent;");

        BorderPane consola = new BorderPane(txtSalida);
        consola.setBottom(txtEntrada);

        SplitPane division = new SplitPane(txtCodigo, consola);
        division.setOrientation(Orientation.HORIZONTAL);
        division.setDividerPositions(0.55);

        setTop(barra);
        setCenter(division);
    }

    // ---------- Construcción de componentes ----------

    private TextArea crearAreaTerminal(String prompt) {
        TextArea area = new TextArea();
        area.setEditable(false);
        area.setWrapText(false);
        area.setFont(Font.font("Consolas", 13));
        area.setPromptText(prompt);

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

    private Button crearBoton(String texto, String color) {
        Button btn = new Button(texto);
        btn.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 3;" +
                        "-fx-border-radius: 3;" +
                        "-fx-padding: 4 12 4 12;" +
                        "-fx-cursor: hand;" +
                        "-fx-focus-color: transparent;" +
                        "-fx-faint-focus-color: transparent;"
        );
        return btn;
    }

    // ---------- Guardar como .c ----------

    private void guardarComo() {
        String codigo = txtCodigo.getText();
        if (codigo == null || codigo.isEmpty()) {
            mostrarModal("No hay código C para guardar.", null);
            return;
        }

        Path destino = pedirRutaC("Guardar código C como...", "programa.c");
        if (destino == null) return;

        try {
            Files.writeString(destino, codigo, StandardCharsets.UTF_8);
            ultimaRutaGuardada = destino;
            mostrarModal("Guardado en:\n" + destino.toAbsolutePath(), null);
        } catch (IOException ex) {
            mostrarModal("No se pudo guardar el archivo:", ex.getMessage());
        }
    }

    /** Abre un FileChooser para elegir un .c. Añade la extensión .c si falta. Devuelve null si se cancela. */
    private Path pedirRutaC(String titulo, String nombreInicial) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle(titulo);
        fileChooser.setInitialFileName(nombreInicial);
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Archivos C (*.c)", "*.c"),
                new FileChooser.ExtensionFilter("Todos los archivos", "*.*")
        );

        Window ventana = getScene() != null ? getScene().getWindow() : null;
        File elegido = fileChooser.showSaveDialog(ventana);
        if (elegido == null) return null;

        String ruta = elegido.getAbsolutePath();
        if (!ruta.toLowerCase().endsWith(".c")) {
            elegido = new File(ruta + ".c");
        }
        return elegido.toPath();
    }

    // ---------- Compilar con gcc ----------

    private void compilar() {
        String codigo = txtCodigo.getText();
        if (codigo == null || codigo.isEmpty()) {
            mostrarModal("No hay código C para compilar.", null);
            return;
        }

        detener();
        ejecutableCompilado = null;
        btnEjecutar.setDisable(true);

        // 1. Resolver la ruta del .c: reutilizar la última guardada si existe; si no, preguntar.
        Path archivoC;
        if (ultimaRutaGuardada != null && Files.exists(ultimaRutaGuardada)) {
            archivoC = ultimaRutaGuardada;
            try {
                Files.writeString(archivoC, codigo, StandardCharsets.UTF_8);
            } catch (IOException ex) {
                mostrarModal("No se pudo actualizar el archivo .c:", ex.getMessage());
                return;
            }
        } else {
            archivoC = pedirRutaC("Guardar código C antes de compilar...", "programa.c");
            if (archivoC == null) return;
            try {
                Files.writeString(archivoC, codigo, StandardCharsets.UTF_8);
                ultimaRutaGuardada = archivoC;
            } catch (IOException ex) {
                mostrarModal("No se pudo guardar el archivo .c:", ex.getMessage());
                return;
            }
        }

        // 2. Calcular la ruta del ejecutable: mismo nombre sin .c
        Path ejecutable = rutaEjecutable(archivoC);

        Task<ResultadoGcc> task = new Task<>() {
            @Override
            protected ResultadoGcc call() throws Exception {
                return ejecutarGcc(archivoC, ejecutable);
            }
        };

        task.setOnSucceeded(e -> {
            ResultadoGcc r = task.getValue();
            StringBuilder sb = new StringBuilder();
            if (!r.salida().isBlank()) sb.append(r.salida());
            if (r.exitCode() == 0) {
                ejecutableCompilado = ejecutable;
                btnEjecutar.setDisable(false);
                sb.append("\nCompilación exitosa.\n");
                sb.append("Código fuente: ").append(archivoC.toAbsolutePath()).append('\n');
                sb.append("Ejecutable:    ").append(ejecutable.toAbsolutePath()).append('\n');
                mostrarModal("Compilación exitosa.", sb.toString());
            } else {
                sb.append("\nError de compilación (código ").append(r.exitCode()).append(").\n");
                sb.append("Código fuente: ").append(archivoC.toAbsolutePath()).append('\n');
                mostrarModal("Error de compilación.", sb.toString());
            }
        });
        task.setOnFailed(e -> {
            Throwable t = task.getException();
            mostrarModal("Error al lanzar gcc:",
                    t == null ? "desconocido" : t.getMessage());
        });

        Thread hilo = new Thread(task, "gcc-compilar");
        hilo.setDaemon(true);
        hilo.start();
    }

    private record ResultadoGcc(int exitCode, String salida) {}

    private ResultadoGcc ejecutarGcc(Path archivoC, Path ejecutable) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(
                "gcc",
                "-std=c99",
                archivoC.toAbsolutePath().toString(),
                "-o",
                ejecutable.toAbsolutePath().toString()
        );
        pb.redirectErrorStream(true);

        Process proc = pb.start();

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                sb.append(linea).append('\n');
            }
        }

        int exitCode = proc.waitFor();
        return new ResultadoGcc(exitCode, sb.toString());
    }

    private Path rutaEjecutable(Path archivoC) {
        String nombre = archivoC.getFileName().toString();
        if (nombre.toLowerCase().endsWith(".c")) {
            nombre = nombre.substring(0, nombre.length() - 2);
        }
        boolean windows = System.getProperty("os.name", "").toLowerCase().contains("win");
        if (windows && !nombre.toLowerCase().endsWith(".exe")) {
            nombre += ".exe";
        }
        return archivoC.resolveSibling(nombre);
    }

    private void ejecutar() {
        if (ejecutableCompilado == null) return;
        detener();
        txtSalida.clear();

        try {
            ProcessBuilder pb = new ProcessBuilder(ejecutableCompilado.toAbsolutePath().toString());
            pb.directory(ejecutableCompilado.toAbsolutePath().getParent().toFile());
            pb.redirectErrorStream(true);
            proceso = pb.start();
        } catch (IOException ex) {
            mostrarModal("No se pudo ejecutar el programa:", ex.getMessage());
            return;
        }

        btnDetener.setDisable(false);
        txtEntrada.setDisable(false);
        txtEntrada.requestFocus();

        Process actual = proceso;
        Thread hilo = new Thread(() -> leerSalida(actual), "programa-salida");
        hilo.setDaemon(true);
        hilo.start();
    }

    /** Corre en un hilo aparte: pasa la salida del programa a la consola. */
    private void leerSalida(Process p) {
        Semaphore turno = new Semaphore(1);
        try (Reader lector = new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8)) {
            char[] bloque = new char[4096];
            int leidos;
            while ((leidos = lector.read(bloque)) != -1) {
                String texto = new String(bloque, 0, leidos);
                turno.acquire();
                Platform.runLater(() -> {
                    if (proceso == p) agregarSalida(texto);
                    turno.release();
                });
            }
            int codigo = p.waitFor();
            Platform.runLater(() -> {
                if (proceso != p) return;
                agregarSalida("\n[Programa finalizado con código " + codigo + "]\n");
                proceso = null;
                btnDetener.setDisable(true);
                txtEntrada.setDisable(true);
            });
        } catch (IOException ex) {
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private void agregarSalida(String texto) {
        txtSalida.appendText(texto);
        int exceso = txtSalida.getLength() - MAX_SALIDA;
        if (exceso > 0) txtSalida.deleteText(0, exceso);
    }

    private void enviarEntrada() {
        if (proceso == null) return;
        String linea = txtEntrada.getText() + "\n";
        txtEntrada.clear();
        try {
            OutputStream salida = proceso.getOutputStream();
            salida.write(linea.getBytes(StandardCharsets.UTF_8));
            salida.flush();
            agregarSalida(linea);
        } catch (IOException ex) {
            agregarSalida("\n[No se pudo enviar la entrada]\n");
        }
    }

    private void detener() {
        if (proceso == null) return;
        Process p = proceso;
        proceso = null;
        p.destroyForcibly().onExit().join();
        agregarSalida("\n[Programa detenido]\n");
        btnDetener.setDisable(true);
        txtEntrada.setDisable(true);
    }

    // ---------- Modal ----------

    /** Muestra un Alert modal. 'detalle' puede ser null o vacío. */
    private void mostrarModal(String encabezado, String detalle) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Código C");
        alert.setHeaderText(encabezado);
        if (detalle != null && !detalle.isBlank()) {
            TextArea area = new TextArea(detalle);
            area.setEditable(false);
            area.setWrapText(true);
            area.setFont(Font.font("Consolas", 12));
            area.setPrefRowCount(4);
            area.setPrefColumnCount(40);
            alert.getDialogPane().setContent(area);
        }
        Window ventana = getScene() != null ? getScene().getWindow() : null;
        if (ventana != null) alert.initOwner(ventana);
        alert.showAndWait();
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
        detener();
        ejecutableCompilado = null;
        btnEjecutar.setDisable(true);
        txtSalida.clear();
        txtCodigo.clear();
        ultimaRutaGuardada = null;
    }
}