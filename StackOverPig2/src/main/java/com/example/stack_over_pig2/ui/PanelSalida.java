package com.example.stack_over_pig2.ui;

import com.example.stack_over_pig2.comun.semantica.EntradaSimbolo;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.text.Font;

import java.util.List;

public class PanelSalida extends TabPane {

    private final TextArea txtConsola;
    private final TextArea txtErrores;
    private final TextArea txtRiscV;
    private final PanelTablaSimbolos panelTabla;

    public PanelSalida() {
        setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);

        txtConsola = crearAreaTerminal();
        txtErrores = crearAreaTerminal();
        txtRiscV = crearAreaTerminal();
        panelTabla = new PanelTablaSimbolos();

        getTabs().addAll(
                new Tab("Consola", txtConsola),
                new Tab("Errores", txtErrores),
                new Tab("Código RISC-V", txtRiscV),
                new Tab("Tabla de Símbolos", panelTabla)
        );
    }

    private TextArea crearAreaTerminal() {
        TextArea area = new TextArea();
        area.setEditable(false);
        area.setWrapText(false);
        area.setFont(Font.font("Consolas", 13));
        area.setStyle(
                "-fx-control-inner-background: #1e1e1e;" +
                        "-fx-text-fill: #d4d4d4;" +
                        "-fx-highlight-fill: #264f78;" +
                        "-fx-highlight-text-fill: #ffffff;"
        );
        return area;
    }

    public void imprimirConsola(String mensaje) {
        txtConsola.appendText(mensaje + "\n");
    }

    public void agregarError(String tipo, int linea, int columna, String mensaje) {
        txtErrores.appendText(
                "[" + tipo + "] línea " + linea + ", col " + columna + ": " + mensaje + "\n"
        );
    }

    public void mostrarCuartetas(String codigo) {
        txtRiscV.setText(codigo);
    }

    public void limpiarTodo() {
        txtConsola.clear();
        txtErrores.clear();
        txtRiscV.clear();
        panelTabla.limpiar();
    }

    public void seleccionarTabCuartetas() {
        getSelectionModel().select(2);
    }

    public void seleccionarTabTablaSimbolos() {
        getSelectionModel().select(3);
    }

    // NUEVO: muestra la tabla de símbolos de cualquier lenguaje
    public void mostrarTablaSimbolos(List<EntradaSimbolo> entradas) {
        panelTabla.setEntradas(entradas);
        seleccionarTabTablaSimbolos();
    }
}