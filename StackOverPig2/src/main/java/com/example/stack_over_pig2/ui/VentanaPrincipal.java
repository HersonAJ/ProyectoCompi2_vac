package com.example.stack_over_pig2.ui;

import com.example.stack_over_pig2.Y.semantica.error.ErrorPosicional;
import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.Y.service.ResultadoCompilacionY;
import com.example.stack_over_pig2.Y.service.ServicioCompilacionY;
import com.example.stack_over_pig2.piglatin.service.ResultadoCompilacionPig;
import com.example.stack_over_pig2.piglatin.service.ServicioCompilacionPig;
import com.example.stack_over_pig2.ui.modelo.Lenguaje;
import com.example.stack_over_pig2.zetariano.semantica.UbicacionArchivoZ;
import com.example.stack_over_pig2.zetariano.service.ResultadoCompilacionZ;
import com.example.stack_over_pig2.zetariano.service.ServicioCompilacionZ;
import javafx.geometry.Orientation;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class VentanaPrincipal {

    private final BorderPane raiz;
    private final Stage stage;
    private final ArbolTrabajo arbol;
    private final PanelEditores panelEditores;
    private final MenuPrincipal menu;
    private final PanelSalida panelSalida;

    // Servicios: solo Y activo por ahora
    private final ServicioCompilacionY servicioY = new ServicioCompilacionY();
    private final ServicioCompilacionZ servicioZ = new ServicioCompilacionZ();
    private final ServicioCompilacionPig servicioPig = new ServicioCompilacionPig();

    public VentanaPrincipal(Stage stage) {
        this.stage = stage;
        raiz = new BorderPane();

        menu = new MenuPrincipal(stage);
        raiz.setTop(menu.getBarra());

        arbol = new ArbolTrabajo();
        arbol.setPrefWidth(260);
        arbol.setOnArchivoSeleccionado(this::abrirArchivoEnEditor);
        raiz.setLeft(arbol);

        panelEditores = new PanelEditores();
        panelSalida = new PanelSalida();

        SplitPane splitCentral = new SplitPane(panelEditores, panelSalida);
        splitCentral.setOrientation(Orientation.VERTICAL);
        splitCentral.setDividerPositions(0.75);
        SplitPane.setResizableWithParent(panelEditores, true);
        SplitPane.setResizableWithParent(panelSalida, true);
        raiz.setCenter(splitCentral);

        Region barraEstado = placeholder("");
        barraEstado.setPrefHeight(24);
        raiz.setBottom(barraEstado);

        menu.onNuevoArchivo     = this::accionNuevoArchivo;
        menu.onAbrirArchivo     = this::accionAbrirArchivo;
        menu.onAbrirCarpeta     = this::accionAbrirCarpeta;
        menu.onGuardar          = this::accionGuardar;
        menu.onGuardarComo      = this::accionGuardarComo;
        menu.onDescargarArchivo = this::accionDescargarArchivo;
        menu.onDescargarCarpeta = this::accionDescargarCarpeta;
        menu.onAnalizar         = this::accionAnalizar;
        menu.onCompilar         = this::accionCompilar;
        menu.onSalir            = () -> stage.close();

        raiz.sceneProperty().addListener((obs, vieja, nueva) -> {
            if (nueva != null) {
                nueva.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                        this::accionGuardar);
                nueva.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN),
                        this::accionGuardarComo);
                nueva.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN),
                        this::accionNuevoArchivo);
                nueva.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN),
                        this::accionAbrirArchivo);
                nueva.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN),
                        this::accionAbrirCarpeta);
                nueva.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.F5),
                        this::accionAnalizar);
                nueva.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.F6),
                        this::accionCompilar);
                nueva.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.Q, KeyCombination.CONTROL_DOWN),
                        () -> stage.close());
            }
        });
    }

    public BorderPane getRaiz() { return raiz; }
    public PanelSalida getPanelSalida() { return panelSalida; }
    public PanelEditores getPanelEditores() { return panelEditores; }
    public ArbolTrabajo getArbol() { return arbol; }

    // ---------- Acciones de archivos ----------

    private void accionAbrirArchivo() {
        GestorArchivos.dialogoAbrirArchivo(stage).ifPresent(this::abrirArchivoEnEditor);
    }

    private void accionAbrirCarpeta() {
        GestorArchivos.dialogoAbrirCarpeta(stage).ifPresent(arbol::abrirCarpeta);
    }

    private void abrirArchivoEnEditor(File archivo) {
        GestorArchivos.leerArchivo(archivo).ifPresent(contenido ->
                panelEditores.abrirArchivo(archivo, contenido));
    }

    private void accionGuardar() {
        Optional<EditorCodigo> editorOpt = panelEditores.editorActivo();
        if (editorOpt.isEmpty()) {
            panelSalida.imprimirConsola("No hay pestaña activa.");
            return;
        }
        EditorCodigo editor = editorOpt.get();
        File archivo = editor.getArchivoActual();
        if (archivo == null) {
            accionGuardarComo();
            return;
        }
        if (GestorArchivos.escribirArchivo(archivo, editor.getTexto())) {
            panelEditores.marcarGuardado(editor);
            panelSalida.imprimirConsola("Guardado: " + archivo.getAbsolutePath());
        } else {
            panelSalida.agregarError("UI", -1, -1, "No se pudo guardar el archivo.");
            panelSalida.enfocarErrores();
        }
        arbol.refrescar();
    }

    private void accionGuardarComo() {
        Optional<EditorCodigo> editorOpt = panelEditores.editorActivo();
        if (editorOpt.isEmpty()) {
            panelSalida.imprimirConsola("No hay pestaña activa.");
            return;
        }
        EditorCodigo editor = editorOpt.get();
        String sugerido = "nuevo.y";
        Tab tabActiva = panelEditores.getSelectionModel().getSelectedItem();
        if (tabActiva != null) {
            sugerido = tabActiva.getText().replaceFirst("^\\* ", "");
        } else if (editor.getArchivoActual() != null) {
            sugerido = editor.getArchivoActual().getName();
        }

        File carpetaProyecto = null;
        if (arbol.getRoot() != null) {
            File raizItem = arbol.getRoot().getValue();
            if (raizItem != null) {
                carpetaProyecto = raizItem.isDirectory() ? raizItem : raizItem.getParentFile();
            }
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Guardar como...");
        fileChooser.setInitialFileName(sugerido);
        if (carpetaProyecto != null && carpetaProyecto.exists()) {
            fileChooser.setInitialDirectory(carpetaProyecto);
        }
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Archivos Y (*.y)", "*.y"),
                new FileChooser.ExtensionFilter("Archivos Zetariano (*.z)", "*.z"),
                new FileChooser.ExtensionFilter("Archivos Pig Latin (*.pig)", "*.pig"),
                new FileChooser.ExtensionFilter("Todos los archivos", "*.*")
        );
        File destino = fileChooser.showSaveDialog(stage);
        if (destino != null) {
            if (GestorArchivos.escribirArchivo(destino, editor.getTexto())) {
                editor.setArchivoActual(destino);
                panelEditores.actualizarArchivoGuardado(editor, destino);
                panelSalida.imprimirConsola("Guardado como: " + destino.getAbsolutePath());
                arbol.refrescar();
            } else {
                panelSalida.agregarError("UI", -1, -1, "No se pudo guardar el archivo.");
                panelSalida.enfocarErrores();
            }
        }
    }

    private void accionDescargarArchivo() {
        Optional<EditorCodigo> editorOpt = panelEditores.editorActivo();
        if (editorOpt.isEmpty()) return;
        EditorCodigo editor = editorOpt.get();
        String sugerido = editor.getArchivoActual() != null
                ? editor.getArchivoActual().getName()
                : "archivo.txt";
        GestorArchivos.dialogoDescargarArchivo(stage, sugerido).ifPresent(destino -> {
            File origen = editor.getArchivoActual();
            if (origen != null) {
                GestorArchivos.copiarArchivo(origen, destino);
            } else {
                GestorArchivos.escribirArchivo(destino, editor.getTexto());
            }
        });
    }

    private void accionDescargarCarpeta() {
        var itemRaiz = arbol.getRoot();
        if (itemRaiz == null) return;
        File origen = itemRaiz.getValue();
        if (origen == null || !origen.isDirectory()) return;
        GestorArchivos.dialogoDescargarCarpeta(stage).ifPresent(destino -> {
            File destinoReal = new File(destino, origen.getName());
            GestorArchivos.copiarCarpeta(origen, destinoReal);
        });
    }

    private void accionNuevoArchivo() {
        List<Lenguaje> lenguajesDisponibles =
                List.of(Lenguaje.Y, Lenguaje.ZETARIANO, Lenguaje.PIG_LATIN);
        ChoiceDialog<Lenguaje> dialog =
                new ChoiceDialog<>(Lenguaje.Y, lenguajesDisponibles);
        dialog.setTitle("Nuevo archivo");
        dialog.setHeaderText("Selecciona el lenguaje del nuevo archivo");
        dialog.setContentText("Lenguaje:");
        dialog.showAndWait().ifPresent(lenguajeSeleccionado ->
                panelEditores.nuevoArchivoVacio(lenguajeSeleccionado));
    }

    // ---------- Analizar ----------

    private void accionAnalizar() {
        Optional<EditorCodigo> editorOpt = panelEditores.editorActivo();
        if (editorOpt.isEmpty()) {
            panelSalida.agregarError("UI", -1, -1, "No hay pestaña activa.");
            panelSalida.enfocarErrores();
            return;
        }
        EditorCodigo editor = editorOpt.get();
        if (editor.getArchivoActual() == null) {
            panelSalida.agregarError("UI", -1, -1,
                    "El archivo no está guardado. Guárdalo (Ctrl+S) antes de analizar.");
            panelSalida.enfocarErrores();
            return;
        }
        Lenguaje lenguaje = editor.getLenguaje();
        if (!lenguaje.esConocido()) {
            panelSalida.agregarError("UI", -1, -1,
                    "No se pudo determinar el lenguaje del archivo.");
            panelSalida.enfocarErrores();
            return;
        }
        panelSalida.limpiarTodo();
        if (lenguaje == Lenguaje.Y) {
            analizarY(editor);
        } else if (lenguaje == Lenguaje.ZETARIANO) {
            analizarZ(editor);
        } else if (lenguaje == Lenguaje.PIG_LATIN) {
            analizarPig(editor);
        } else {
            panelSalida.agregarError("UI", -1, -1,
                    "Lenguaje no soportado: " + lenguaje.getNombreVisible());
            panelSalida.enfocarErrores();
        }
    }

    private void analizarY(EditorCodigo editor) {
        panelSalida.imprimirConsola("Analizando " + editor.getArchivoActual().getName() + " como Y?");
        ResultadoCompilacionY resultado = servicioY.analizar(editor.getTexto());
        imprimirErroresY(resultado);

        // Las tablas solo existen si el análisis llegó hasta la fase semántica
        if (resultado.getTablaSimbolos() != null) {
            panelSalida.mostrarTablaSimbolos(resultado.getTablaSimbolos().getRegistroCompleto());
        }
        if (resultado.getTablaTipos() != null) {
            panelSalida.mostrarTablaTipos(resultado.getTablaTipos().getRegistroCompleto());
        }

        if (resultado.isExitoso()) {
            panelSalida.imprimirConsola("Análisis exitoso. Sin errores.");
        } else {
            panelSalida.imprimirConsola("Análisis finalizado con "
                    + panelSalida.totalErrores() + " error(es).");
            panelSalida.enfocarErrores();
        }
    }

    private void analizarZ(EditorCodigo editor) {
        panelSalida.imprimirConsola("Analizando " + editor.getArchivoActual().getName() + " como Zetariano");
        Path archivo = editor.getArchivoActual().toPath();
        Path raiz = carpetaRaizProyecto(archivo);
        UbicacionArchivoZ ubicacion = new UbicacionArchivoZ(archivo, raiz);

        ResultadoCompilacionZ resultado = servicioZ.analizar(editor.getTexto(), Map.of(), ubicacion);

        resultado.getErroresLexicos().forEach(e ->
                panelSalida.agregarError("Léxico", e.getLinea(), e.getColumna(), e.getMensaje()));
        resultado.getErroresSintacticos().forEach(e ->
                panelSalida.agregarError("Sintáctico", e.getLinea(), e.getColumna(), e.getMensaje()));
        resultado.getErroresSemanticos().forEach(e ->
                panelSalida.agregarError("Semántico", e.linea(), e.columna(), e.categoria() + ": " + e.mensaje()));
        resultado.getMensajesInternos().forEach(m ->
                panelSalida.agregarError("Interno", -1, -1, m));

        if (resultado.getTablaTipos() != null) {
            panelSalida.mostrarTablaTipos(resultado.getTablaTipos().getRegistroCompleto());
        }
        if (resultado.getTablaSimbolos() != null) {
            panelSalida.mostrarTablaSimbolos(resultado.getTablaSimbolos().getRegistroCompleto());
        }

        if (resultado.isExitoso()) {
            panelSalida.imprimirConsola("Análisis exitoso. Sin errores.");
        } else {
            panelSalida.imprimirConsola("Análisis finalizado con " + panelSalida.totalErrores() + " error(es).");
            panelSalida.enfocarErrores();
        }
    }

    /** Raíz del proyecto: la carpeta abierta en el árbol (con "Abrir carpeta"), o la carpeta del archivo si no hay árbol. */
    private Path carpetaRaizProyecto(Path archivo) {
        if (arbol.getRoot() != null && arbol.getRoot().getValue() != null) {
            File raiz = arbol.getRoot().getValue();
            if (raiz.isDirectory()) return raiz.toPath();
        }
        return archivo.toAbsolutePath().getParent();
    }

    private void analizarPig(EditorCodigo editor) {
        panelSalida.imprimirConsola("Analizando " + editor.getArchivoActual().getName() + " como Pig Latin");

        Path carpetaRaiz = carpetaRaizProyecto(editor.getArchivoActual().toPath());
        ResultadoCompilacionPig resultado = servicioPig.analizar(editor.getTexto(), carpetaRaiz);

        resultado.getErroresLexicos().forEach(e ->
                panelSalida.agregarError("Léxico", e.getLinea(), e.getColumna(), e.getMensaje()));
        resultado.getErroresSintacticos().forEach(e ->
                panelSalida.agregarError("Sintáctico", e.getLinea(), e.getColumna(), e.getMensaje()));
        resultado.getErroresImportados().forEach(e ->
                panelSalida.agregarError(e.tipo(), e.linea(), e.columna(), "[" + e.archivo() + "] " + e.mensaje()));
        resultado.getErroresSemanticos().forEach(e ->
                panelSalida.agregarError("Semántico", e.linea(), e.columna(), e.categoria() + ": " + e.mensaje()));
        resultado.getMensajesInternos().forEach(m ->
                panelSalida.agregarError("Interno", -1, -1, m));

        if (resultado.getTablaSimbolos() != null) {
            panelSalida.mostrarTablaSimbolos(resultado.getTablaSimbolos().getRegistroCompleto());
        }
        if (resultado.getTablaTipos() != null) {
            panelSalida.mostrarTablaTipos(resultado.getTablaTipos().getRegistroCompleto());
        }
        if (resultado.getProgramaC3D() != null) {
            panelSalida.imprimirConsola("=== CUARTETAS ===");
            panelSalida.imprimirConsola(resultado.getProgramaC3D().volcar());
        }
        if (resultado.getProgramaC3D() != null) {
            panelSalida.mostrarCuartetas(resultado.getProgramaC3D());
        }
        if (resultado.getCodigoC() != null) {
            panelSalida.mostrarCodigoC(resultado.getCodigoC());
        }
        if (resultado.getCodigoRiscV() != null) {
            panelSalida.mostrarCodigoRiscV(resultado.getCodigoRiscV());
        }

        if (resultado.isExitoso()) {
            panelSalida.imprimirConsola("Análisis exitoso. Sin errores.");
        } else {
            panelSalida.imprimirConsola("Análisis finalizado con " + panelSalida.totalErrores() + " error(es).");
            panelSalida.enfocarErrores();
        }
    }

    // ---------- Compilar a RISC-V ----------

    private void accionCompilar() {
        Optional<EditorCodigo> editorOpt = panelEditores.editorActivo();
        if (editorOpt.isEmpty()) {
            panelSalida.agregarError("UI", -1, -1, "No hay pestaña activa.");
            panelSalida.enfocarErrores();
            return;
        }
        EditorCodigo editor = editorOpt.get();
        if (editor.getArchivoActual() == null) {
            panelSalida.agregarError("UI", -1, -1,
                    "El archivo no está guardado. Guárdalo (Ctrl+S) antes de compilar.");
            panelSalida.enfocarErrores();
            return;
        }
        Lenguaje lenguaje = editor.getLenguaje();
        if (lenguaje != Lenguaje.PIG_LATIN) {
            panelSalida.imprimirConsola(
                    "La compilación a RISC-V solo está disponible para archivos .pig.");
            return;
        }
        // TODO: implementar cuando exista ServicioCompilacionPig.compilarRiscV(...)
        panelSalida.imprimirConsola("Compilación a RISC-V aún no implementada.");
    }

    // ---------- Impresión de errores ----------

    private void imprimirErroresY(ResultadoCompilacionY resultado) {
        for (ErrorPosicional e : resultado.getErroresLexicos())
            panelSalida.agregarError("Léxico", e.getLinea(), e.getColumna(), e.getMensaje());
        for (ErrorPosicional e : resultado.getErroresSintacticos())
            panelSalida.agregarError("Sintáctico", e.getLinea(), e.getColumna(), e.getMensaje());
        for (ErrorSemantico e : resultado.getErroresSemanticos())
            panelSalida.agregarError(e.categoria(), e.linea(), e.columna(), e.mensaje());
        for (String e : resultado.getMensajesInternos())
            panelSalida.agregarError("Interno", -1, -1, e);
    }

    // ---------- Helpers ----------

    private static Region placeholder(String texto) {
        Label l = new Label(texto);
        l.setMaxWidth(Double.MAX_VALUE);
        l.setMaxHeight(Double.MAX_VALUE);
        l.setStyle("-fx-alignment: center; -fx-text-fill: #888; -fx-border-color: #ccc;");
        return l;
    }
}