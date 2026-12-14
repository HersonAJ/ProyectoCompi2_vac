package com.example.stack_over_pig2.ui;

import com.example.stack_over_pig2.comun.semantica.EntradaSimbolo;
import javafx.collections.FXCollections;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;

import java.util.List;

public class PanelTablaSimbolos extends BorderPane {

    private final TableView<EntradaSimbolo> tabla;

    public PanelTablaSimbolos() {
        tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPlaceholder(new javafx.scene.control.Label("Aún no hay símbolos. Ejecuta 'Analizar'."));

        TableColumn<EntradaSimbolo, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(60);

        TableColumn<EntradaSimbolo, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));

        TableColumn<EntradaSimbolo, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().categoria().name()));

        TableColumn<EntradaSimbolo, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));

        TableColumn<EntradaSimbolo, Integer> colNumParams = new TableColumn<>("# Params");
        colNumParams.setCellValueFactory(new PropertyValueFactory<>("numParametros"));
        colNumParams.setPrefWidth(80);

        TableColumn<EntradaSimbolo, String> colAmbito = new TableColumn<>("Ámbito");
        colAmbito.setCellValueFactory(new PropertyValueFactory<>("ambito"));
        colAmbito.setCellValueFactory(new PropertyValueFactory<>("ambito"));

        TableColumn<EntradaSimbolo, Integer> colAlcance = new TableColumn<>("Alcance");
        colAlcance.setCellValueFactory(new PropertyValueFactory<>("alcance"));
        colAlcance.setPrefWidth(80);

        tabla.getColumns().addAll(colId, colNombre, colCategoria, colTipo,
                colNumParams, colAmbito, colAlcance);

        setCenter(tabla);
    }

    public void setEntradas(List<EntradaSimbolo> entradas) {
        tabla.setItems(FXCollections.observableArrayList(entradas));
        tabla.refresh();
    }

    public void limpiar() {
        tabla.getItems().clear();
    }
}