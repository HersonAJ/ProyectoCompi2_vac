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

import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PanelRiscV extends BorderPane {

    // ---------- Editor y consola ----------

    private final CodeArea txtCodigo;
    private final Button btnGuardar;
    private final Button btnEjecutar;
    private final Button btnDetener;
    private final TextArea txtSalida;
    private final TextField txtEntrada;

    private static final int MAX_SALIDA = 100_000;

    /** Ruta fija del JAR de RARS, relativa al working dir de la app. */
    private static final String RARS_JAR = "lib/rars1_6.jar";

    private Process proceso;
    private Path ultimaRutaGuardada;

    // ---------- Resaltado de sintaxis RISC-V ----------

    private static final Pattern PATRON_RISCV = Pattern.compile(
            "(?<COMMENT>#[^\\r\\n]*)"
                    + "|(?<LABEL>^[ \\t]*[A-Za-z_][A-Za-z0-9_]*:)"
                    + "|(?<DIRECTIVE>\\.[A-Za-z_][A-Za-z0-9_]*)"
                    + "|(?<REGISTER>\\b(?:x(?:[0-9]|[12][0-9]|3[01])|"
                    + "zero|ra|sp|gp|tp|t[0-6]|s(?:[0-9]|1[01])|a[0-7])\\b)"
                    + "|(?<INSTRUCTION>\\b(?:add|addi|sub|lui|auipc|"
                    + "xor|xori|or|ori|and|andi|sll|slli|srl|srli|sra|srai|"
                    + "slt|slti|sltu|sltiu|"
                    + "beq|bne|blt|bge|bltu|bgeu|"
                    + "jal|jalr|"
                    + "lb|lh|lw|lbu|lhu|sb|sh|sw|"
                    + "ecall|ebreak|"
                    + "fence|fence\\.i|"
                    + "li|la|mv|nop|j|jr|ret|call|tail)\\b)"
                    + "|(?<NUMBER>\\b(?:0[xX][0-9a-fA-F]+|"
                    + "0[bB][01]+|"
                    + "[-+]?\\d+)\\b)"
                    + "|(?<STRING>\"(?:\\\\.|[^\"\\\\])*\")"
                    + "|(?<CHAR>'(?:\\\\.|[^'\\\\])*')",
            Pattern.MULTILINE
    );

    private static final Pattern PATRON_IDENTIFICADOR =
            Pattern.compile("\\b[A-Za-z_][A-Za-z0-9_]*\\b");

    private static final Pattern PATRON_IDENTIFICADOR_SIMPLE =
            Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    public PanelRiscV() {

        txtCodigo = crearEditorCodigo();

        var css = getClass().getResource("codigo-riscv.css");
        if (css != null) {
            txtCodigo.getStylesheets().add(css.toExternalForm());
        } else {
            // fallback: sin CSS, igual funciona
            System.out.println("Aviso: no se encontró codigo-riscv.css");
        }

        btnGuardar = crearBoton("Guardar como...", "#388E3C");
        btnEjecutar = crearBoton("Ejecutar", "#F57C00");
        btnDetener = crearBoton("Detener", "#C62828");
        btnDetener.setDisable(true);

        txtSalida = crearAreaTerminal("Salida del programa RISC-V.");
        txtEntrada = new TextField();
        txtEntrada.setPromptText("Escribe una entrada y presiona Enter");
        txtEntrada.setDisable(true);

        btnGuardar.setOnAction(e -> guardarComo());
        btnEjecutar.setOnAction(e -> ejecutar());
        btnDetener.setOnAction(e -> detener());
        txtEntrada.setOnAction(e -> enviarEntrada());

        ToolBar barra = new ToolBar(btnGuardar, btnEjecutar, btnDetener);
        barra.setStyle("-fx-background-color: #252526;" + "-fx-border-color: transparent;");

        BorderPane consola = new BorderPane(txtSalida);
        consola.setBottom(txtEntrada);

        SplitPane division = new SplitPane(txtCodigo, consola);
        division.setOrientation(Orientation.HORIZONTAL);
        division.setDividerPositions(0.55);

        setTop(barra);
        setCenter(division);
    }

    // =========================================================
    // EDITOR
    // =========================================================

    private CodeArea crearEditorCodigo() {
        CodeArea area = new CodeArea();
        area.setEditable(false);
        area.setWrapText(false);
        area.setParagraphGraphicFactory(LineNumberFactory.get(area));
        area.setStyle(
                "-fx-font-family: 'Consolas', 'Monospaced';" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-color: #1e1e1e;"
        );
        area.caretPositionProperty().addListener((o, a, n) -> aplicarResaltado());
        area.selectionProperty().addListener((o, a, n) -> aplicarResaltado());
        return area;
    }

    private void aplicarResaltado() {
        String codigo = txtCodigo.getText();
        if (codigo == null || codigo.isEmpty()) {
            return;
        }

        String[] estilos = new String[codigo.length()];
        Arrays.fill(estilos, "");

        // 1. Tokens
        Matcher m = PATRON_RISCV.matcher(codigo);
        while (m.find()) {
            String estilo = null;
            if (m.group("COMMENT") != null) estilo = "comment";
            else if (m.group("LABEL") != null) estilo = "label";
            else if (m.group("DIRECTIVE") != null) estilo = "directive";
            else if (m.group("REGISTER") != null) estilo = "register";
            else if (m.group("INSTRUCTION") != null) estilo = "instruction";
            else if (m.group("NUMBER") != null) estilo = "number";
            else if (m.group("STRING") != null) estilo = "string";
            else if (m.group("CHAR") != null) estilo = "character";

            if (estilo != null) {
                for (int i = m.start(); i < m.end(); i++) estilos[i] = estilo;
            }
        }

        // 2. Palabra bajo el cursor
        int inicio = -1, fin = -1;
        int posicion = txtCodigo.getCaretPosition();
        if (posicion > 0 && posicion == codigo.length()) posicion--;
        if (posicion >= 0 && posicion < codigo.length()) {
            if (!esCaracterIdentificador(codigo.charAt(posicion))
                    && posicion > 0
                    && esCaracterIdentificador(codigo.charAt(posicion - 1))) {
                posicion--;
            }
            if (esCaracterIdentificador(codigo.charAt(posicion))) {
                inicio = posicion;
                fin = posicion + 1;
                while (inicio > 0 && esCaracterIdentificador(codigo.charAt(inicio - 1))) inicio--;
                while (fin < codigo.length() && esCaracterIdentificador(codigo.charAt(fin))) fin++;
            }
        }

        // 3. Coincidencias
        if (inicio >= 0 && fin > inicio) {
            String id = codigo.substring(inicio, fin);
            if (PATRON_IDENTIFICADOR_SIMPLE.matcher(id).matches()) {
                Matcher coinc = PATRON_IDENTIFICADOR.matcher(codigo);
                while (coinc.find()) {
                    if (coinc.group().equals(id)) {
                        for (int i = coinc.start(); i < coinc.end(); i++) {
                            estilos[i] = estilos[i].isEmpty()
                                    ? "occurrence"
                                    : estilos[i] + " occurrence";
                        }
                    }
                }
            }
        }

        // 4. StyleSpans
        StyleSpansBuilder<Collection<String>> builder = new StyleSpansBuilder<>();
        int inicioGrupo = 0;
        while (inicioGrupo < estilos.length) {
            String estiloActual = estilos[inicioGrupo];
            int finGrupo = inicioGrupo + 1;
            while (finGrupo < estilos.length && estilos[finGrupo].equals(estiloActual)) {
                finGrupo++;
            }
            Collection<String> clases = estiloActual.isEmpty()
                    ? Collections.emptyList()
                    : Arrays.asList(estiloActual.split(" "));
            builder.add(clases, finGrupo - inicioGrupo);
            inicioGrupo = finGrupo;
        }
        txtCodigo.setStyleSpans(0, builder.create());
    }

    private boolean esCaracterIdentificador(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    // =========================================================
    // COMPONENTES
    // =========================================================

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
        area.skinProperty().addListener((o, v, n) -> aplicarEstilos.run());
        area.sceneProperty().addListener((o, v, n) -> {
            if (n != null) Platform.runLater(aplicarEstilos);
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

    // =========================================================
    // GUARDAR COMO .asm
    // =========================================================

    private void guardarComo() {
        String codigo = txtCodigo.getText();
        if (codigo == null || codigo.isEmpty()) {
            mostrarModal("No hay código RISC-V para guardar.", null);
            return;
        }
        Path destino = pedirRutaAsm("Guardar código RISC-V como...", "programa.asm");
        if (destino == null) return;
        try {
            Files.writeString(destino, codigo, StandardCharsets.UTF_8);
            ultimaRutaGuardada = destino;
            mostrarModal("Guardado en:\n" + destino.toAbsolutePath(), null);
        } catch (IOException ex) {
            mostrarModal("No se pudo guardar el archivo:", ex.getMessage());
        }
    }

    private Path pedirRutaAsm(String titulo, String nombreInicial) {
        FileChooser fc = new FileChooser();
        fc.setTitle(titulo);
        fc.setInitialFileName(nombreInicial);
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Archivos RISC-V (*.asm, *.s)", "*.asm", "*.s"),
                new FileChooser.ExtensionFilter("Todos los archivos", "*.*")
        );
        Window ventana = getScene() != null ? getScene().getWindow() : null;
        File elegido = fc.showSaveDialog(ventana);
        if (elegido == null) return null;
        String ruta = elegido.getAbsolutePath();
        if (!ruta.toLowerCase().endsWith(".asm") && !ruta.toLowerCase().endsWith(".s")) {
            elegido = new File(ruta + ".asm");
        }
        return elegido.toPath();
    }

    // =========================================================
    // EJECUTAR CON RARS
    // =========================================================

    private void ejecutar() {
        String codigo = txtCodigo.getText();
        if (codigo == null || codigo.trim().isEmpty()) {
            mostrarModal("No hay código RISC-V para ejecutar.", null);
            return;
        }

        detener();
        txtSalida.clear();

        // Ruta del .asm: si ya se guardó, se sobreescribe; si no, temporal.
        Path archivoAsm;
        try {
            if (ultimaRutaGuardada != null && Files.exists(ultimaRutaGuardada)) {
                archivoAsm = ultimaRutaGuardada;
                Files.writeString(archivoAsm, codigo, StandardCharsets.UTF_8);
            } else {
                archivoAsm = Files.createTempFile("programa_", ".asm");
                Files.writeString(archivoAsm, codigo, StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            mostrarModal("No se pudo escribir el .asm:", ex.getMessage());
            return;
        }

        Path rars = Path.of(RARS_JAR).toAbsolutePath();
        if (!Files.exists(rars)) {
            mostrarModal("No se encontró el JAR de RARS:",
                    "Ruta esperada: " + rars + "\nColoca rars1_6.jar en esa ubicación.");
            return;
        }

        Path errores;
        try {
            errores = Files.createTempFile("rars_err_", ".txt");
            errores.toFile().deleteOnExit();
            ProcessBuilder pb = new ProcessBuilder(
                    "java", "-jar", rars.toString(),
                    "nc",
                    "me",   // mensajes de RARS por stderr
                    "ae2",  // codigo 2 si no ensambla
                    "se3",  // codigo 3 si falla al ejecutar
                    archivoAsm.toAbsolutePath().toString()
            );
            pb.redirectError(errores.toFile());
            proceso = pb.start();
        } catch (IOException ex) {
            mostrarModal("No se pudo lanzar RARS:", ex.getMessage());
            return;
        }

        btnDetener.setDisable(false);
        txtEntrada.setDisable(false);
        txtEntrada.requestFocus();

        Process actual = proceso;
        Thread hilo = new Thread(() -> leerSalida(actual, errores), "rars-salida");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void leerSalida(Process p, Path errores) {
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
            String detalle = codigo == 0 ? "" : new String(Files.readAllBytes(errores), StandardCharsets.UTF_8);
            Platform.runLater(() -> {
                if (proceso != p) return;
                agregarSalida(detalle);
                agregarSalida("\n[RARS finalizó con código " + codigo + "]\n");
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
        agregarSalida("\n[Proceso RARS detenido]\n");
        btnDetener.setDisable(true);
        txtEntrada.setDisable(true);
    }

    // =========================================================
    // MODAL
    // =========================================================

    private void mostrarModal(String encabezado, String detalle) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Código RISC-V");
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

    // =========================================================
    // API PÚBLICA
    // =========================================================

    public void setCodigoRiscV(String codigo) {
        txtCodigo.replaceText(codigo == null ? "" : codigo);
        aplicarResaltado();
        txtCodigo.moveTo(0);
    }

    public String getCodigoRiscV() {
        return txtCodigo.getText();
    }

    public void limpiar() {
        detener();
        txtSalida.clear();
        txtCodigo.clear();
        ultimaRutaGuardada = null;
        aplicarResaltado();
    }
}