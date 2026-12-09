package com.example.stack_over_pig2.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        VentanaPrincipal ventana = new VentanaPrincipal(stage);

        Scene scene = new Scene(ventana.getRaiz(), 1280, 800);

        stage.setTitle("Contacto 3xtrat3rr3str3D");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }
}
