package com.example.stack_over_pig2.ui;

import com.example.stack_over_pig2.comun.semantica.EntradaSimbolo;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;

import java.util.List;

public class PanelTablaSimbolos extends BorderPane {

    private final TableView<EntradaSimbolo> tabla;

    public PanelTablaSimbolos() {
        tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPlaceholder(new Label("Aún no hay símbolos. Ejecuta 'Analizar'."));
        // Permite seleccionar varias filas (Ctrl/Shift + clic)
        tabla.getSelectionModel().setSelectionMode(javafx.scene.control.SelectionMode.MULTIPLE);

        TableColumn<EntradaSimbolo, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().id()));
        colId.setPrefWidth(50);

        TableColumn<EntradaSimbolo, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().nombre()));

        TableColumn<EntradaSimbolo, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().categoria().name()));

        TableColumn<EntradaSimbolo, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(valor(c.getValue().tipo())));

        TableColumn<EntradaSimbolo, Number> colNumParams = new TableColumn<>("# Params");
        colNumParams.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().numParametros()));
        colNumParams.setPrefWidth(70);

        TableColumn<EntradaSimbolo, String> colAmbito = new TableColumn<>("Ámbito");
        colAmbito.setCellValueFactory(c -> new SimpleStringProperty(valor(c.getValue().ambito())));

        TableColumn<EntradaSimbolo, Number> colAlcance = new TableColumn<>("Alcance");
        colAlcance.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().alcance()));
        colAlcance.setPrefWidth(70);

        TableColumn<EntradaSimbolo, Number> colLinea = new TableColumn<>("Línea");
        colLinea.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().linea()));
        colLinea.setPrefWidth(60);

        TableColumn<EntradaSimbolo, Number> colColumna = new TableColumn<>("Columna");
        colColumna.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().columna()));
        colColumna.setPrefWidth(70);

        TableColumn<EntradaSimbolo, String> colDetalle = new TableColumn<>("Detalle");
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(valor(c.getValue().detalle())));

        tabla.getColumns().addAll(colId, colNombre, colCategoria, colTipo, colNumParams,
                colAmbito, colAlcance, colLinea, colColumna, colDetalle);

        // Menú contextual
        ContextMenu menu = new ContextMenu();
        MenuItem copiarSeleccionados = new MenuItem("Copiar seleccionados");
        copiarSeleccionados.setOnAction(e -> copiar(true));
        copiarSeleccionados.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));

        MenuItem copiarTodo = new MenuItem("Copiar todo");
        copiarTodo.setOnAction(e -> copiar(false));

        menu.getItems().addAll(copiarSeleccionados, copiarTodo);
        tabla.setContextMenu(menu);

        // Ctrl+C cuando la tabla tiene foco
        tabla.setOnKeyPressed(event -> {
            if (event.isControlDown() && event.getCode() == KeyCode.C) {
                copiar(true);
                event.consume();
            }
        });

        setCenter(tabla);
    }

    /** Los campos null (tipo de un constructor, detalle vacío) se muestran como "—". */
    private static String valor(String s) {
        return s == null ? "—" : s;
    }

    public void setEntradas(List<EntradaSimbolo> entradas) {
        tabla.setItems(FXCollections.observableArrayList(entradas));
        tabla.refresh();
    }

    public void limpiar() {
        tabla.getItems().clear();
    }

    // ---------- Copiar ----------

    /** Copia la tabla al portapapeles. Si 'soloSeleccionados' y hay selección, copia solo esas filas. */
    private void copiar(boolean soloSeleccionados) {
        List<EntradaSimbolo> filas;
        if (soloSeleccionados && !tabla.getSelectionModel().getSelectedItems().isEmpty()) {
            filas = tabla.getSelectionModel().getSelectedItems();
        } else {
            filas = tabla.getItems();
        }
        if (filas.isEmpty()) return;

        StringBuilder sb = new StringBuilder();
        sb.append("ID\tNombre\tCategoría\tTipo\t# Params\tÁmbito\tAlcance\tLínea\tColumna\tDetalle\n");
        for (EntradaSimbolo e : filas) {
            sb.append(e.id()).append('\t')
                    .append(e.nombre()).append('\t')
                    .append(e.categoria().name()).append('\t')
                    .append(valor(e.tipo())).append('\t')
                    .append(e.numParametros()).append('\t')
                    .append(valor(e.ambito())).append('\t')
                    .append(e.alcance()).append('\t')
                    .append(e.linea()).append('\t')
                    .append(e.columna()).append('\t')
                    .append(valor(e.detalle())).append('\n');
        }

        ClipboardContent contenido = new ClipboardContent();
        contenido.putString(sb.toString());
        Clipboard.getSystemClipboard().setContent(contenido);
    }
}