package com.example.stack_over_pig2.ui;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuadruplo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;

import java.util.ArrayList;
import java.util.List;

public class PanelTablaCuartetas extends BorderPane {
    private final TableView<FilaCuadruplo> tabla;

    public PanelTablaCuartetas() {
        tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPlaceholder(new Label("Aún no hay cuartetas."));

        TableColumn<FilaCuadruplo, String> colFuncion = new TableColumn<>("Función");
        colFuncion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().funcion()));
        colFuncion.setPrefWidth(180);

        TableColumn<FilaCuadruplo, Number> colIndice = new TableColumn<>("#");
        colIndice.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().indice()));
        colIndice.setPrefWidth(50);

        TableColumn<FilaCuadruplo, String> colOp = new TableColumn<>("op");
        colOp.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().op()));
        colOp.setPrefWidth(100);

        TableColumn<FilaCuadruplo, String> colArg1 = new TableColumn<>("arg1");
        colArg1.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().arg1()));
        colArg1.setPrefWidth(150);

        TableColumn<FilaCuadruplo, String> colArg2 = new TableColumn<>("arg2");
        colArg2.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().arg2()));
        colArg2.setPrefWidth(150);

        TableColumn<FilaCuadruplo, String> colResultado = new TableColumn<>("resultado");
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().resultado()));
        colResultado.setPrefWidth(150);

        tabla.getColumns().addAll(colFuncion, colIndice, colOp, colArg1, colArg2, colResultado);
        setCenter(tabla);
    }

    public void setPrograma(ProgramaC3D programa) {
        if (programa == null) { tabla.getItems().clear(); return; }
        List<FilaCuadruplo> filas = new ArrayList<>();
        int i = 1; // contador global, empieza en 1
        for (FuncionC3D f : programa.funciones()) {
            for (Cuarteta c : f.cuartetas()) {
                Cuadruplo q = c.cuadruplo();
                filas.add(new FilaCuadruplo(f.nombre(), i++, q.op(), q.arg1(), q.arg2(), q.resultado()));
            }
        }
        tabla.setItems(FXCollections.observableArrayList(filas));
        tabla.refresh();
    }

    public void limpiar() { tabla.getItems().clear(); }
}
