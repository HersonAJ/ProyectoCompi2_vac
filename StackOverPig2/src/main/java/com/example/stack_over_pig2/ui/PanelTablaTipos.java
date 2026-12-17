package com.example.stack_over_pig2.ui;

import com.example.stack_over_pig2.comun.semantica.EntradaTipo;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;

import java.util.List;

public class PanelTablaTipos extends BorderPane {

    private final TableView<EntradaTipo> tabla;

    public PanelTablaTipos() {
        tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPlaceholder(new Label("Aún no hay tipos. Ejecuta 'Analizar'."));

        TableColumn<EntradaTipo, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().id()));
        colId.setPrefWidth(50);

        TableColumn<EntradaTipo, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().nombre()));

        TableColumn<EntradaTipo, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().categoria().name()));

        TableColumn<EntradaTipo, String> colTipoBase = new TableColumn<>("TipoBase");
        colTipoBase.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().idTipoBase() == null ? "—" : String.valueOf(c.getValue().idTipoBase())));

        TableColumn<EntradaTipo, String> colPadre = new TableColumn<>("Padre");
        colPadre.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().padre() == null ? "—" : c.getValue().padre()));

        TableColumn<EntradaTipo, String> colDim = new TableColumn<>("Dim");
        colDim.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().dimensiones() == 0 ? "—" : String.valueOf(c.getValue().dimensiones())));

        TableColumn<EntradaTipo, String> colBytes = new TableColumn<>("Bytes");
        colBytes.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().tamanoBytes() + (c.getValue().esReferencia() ? " (ref)" : "")));

        TableColumn<EntradaTipo, String> colAmbito = new TableColumn<>("Ámbito");
        colAmbito.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().ambito()));

        tabla.getColumns().addAll(colId, colNombre, colCategoria, colTipoBase,
                colPadre, colDim, colBytes, colAmbito);

        setCenter(tabla);
    }

    public void setEntradas(List<EntradaTipo> entradas) {
        tabla.setItems(FXCollections.observableArrayList(entradas));
        tabla.refresh();
    }

    public void limpiar() {
        tabla.getItems().clear();
    }
}