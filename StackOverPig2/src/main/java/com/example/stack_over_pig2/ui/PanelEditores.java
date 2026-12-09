package com.example.stack_over_pig2.ui;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;

public class PanelEditores extends TabPane {

    public PanelEditores() {
        setTabClosingPolicy(TabClosingPolicy.ALL_TABS);

        Tab inicial = new Tab("nuevo.y", crearEditor());
        getTabs().add(inicial);
        getSelectionModel().select(inicial);
    }

    public TextArea nuevoArchivoVacio(String nombre) {
        TextArea area = crearEditor();
        Tab tab = new Tab(nombre, area);
        getTabs().add(tab);
        getSelectionModel().select(tab);
        return area;
    }

    private TextArea crearEditor() {
        TextArea area = new TextArea();
        area.setStyle(
                "-fx-font-family: 'Consolas';" +
                        "-fx-font-size: 14px;"
        );
        area.setWrapText(false);
        return area;
    }
}