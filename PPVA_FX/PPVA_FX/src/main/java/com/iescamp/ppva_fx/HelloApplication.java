package com.iescamp.ppva_fx;

import usuarios.Usuario;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class HelloApplication extends Application {

    // Variable global para controlar quién ha iniciado sesión
    public static Usuario usuarioLogueado = null;
    private static Stage mainStage;

    @Override
    public void start(Stage stage) throws IOException {
        mainStage = stage;
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("inicioSesion-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle("PPVA - Acceso al Sistema");
        stage.setScene(scene);
        stage.show();
    }

    public static void cambiarEscena(String fxml, String titulo) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource(fxml));
        Scene scene = new Scene(fxmlLoader.load());
        mainStage.setTitle(titulo);
        mainStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch();
    }
}