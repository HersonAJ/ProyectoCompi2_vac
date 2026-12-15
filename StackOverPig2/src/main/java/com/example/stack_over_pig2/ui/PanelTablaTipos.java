package com.example.stack_over_pig2.ui;

import com.example.stack_over_pig2.comun.semantica.EntradaTipo;
import javafx.collections.FXCollections;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;

import java.util.List;

public class PanelTablaTipos extends BorderPane {

    private final TableView<EntradaTipo> tabla;

    public PanelTablaTipos() {
        tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPlaceholder(new javafx.scene.control.Label("Aún no hay tipos. Ejecuta 'Analizar'."));

        TableColumn<EntradaTipo, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(60);

        TableColumn<EntradaTipo, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        TableColumn<EntradaTipo, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().categoria().name()));

        TableColumn<EntradaTipo, Integer> colBase = new TableColumn<>("Tipo base");
        colBase.setCellValueFactory(new PropertyValueFactory<>("idTipoBase"));

        TableColumn<EntradaTipo, String> colPadre = new TableColumn<>("Padre");
        colPadre.setCellValueFactory(new PropertyValueFactory<>("padre"));

        TableColumn<EntradaTipo, Integer> colDimensiones = new TableColumn<>("Dim.");
        colDimensiones.setCellValueFactory(new PropertyValueFactory<>("dimensiones"));
        colDimensiones.setPrefWidth(60);

        TableColumn<EntradaTipo, Integer> colBytes = new TableColumn<>("Bytes");
        colBytes.setCellValueFactory(new PropertyValueFactory<>("bytes"));
        colBytes.setPrefWidth(60);

        TableColumn<EntradaTipo, Boolean> colReferencia = new TableColumn<>("Ref.");
        colReferencia.setCellValueFactory(new PropertyValueFactory<>("esReferencia"));
        colReferencia.setPrefWidth(60);

        TableColumn<EntradaTipo, String> colAmbito = new TableColumn<>("Ámbito");
        colAmbito.setCellValueFactory(new PropertyValueFactory<>("ambito"));

        tabla.getColumns().addAll(colId, colNombre, colCategoria, colBase, colPadre,
                colDimensiones, colBytes, colReferencia, colAmbito);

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