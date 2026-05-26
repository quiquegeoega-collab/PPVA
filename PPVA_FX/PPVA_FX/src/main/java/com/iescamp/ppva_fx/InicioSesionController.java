package com.iescamp.ppva_fx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;
import listas.ListaUsuarios;
import usuarios.Usuario;
import usuarios.Administrador;
import usuarios.Cliente;

public class InicioSesionController {

    @FXML private TextField usuarioTextField;
    @FXML private TextField contrasenaTextField;

    private ListaUsuarios listaUsuarios;

    @FXML
    public void initialize() {
        listaUsuarios = new ListaUsuarios();
        // Carga los usuarios desde el fichero al arrancar la pantalla
        miLibreria.Ficheros.cargaUsuarios(listaUsuarios);
        if (listaUsuarios.totalUsuarios() == 0) {
            Administrador adminMaestro = new Administrador(
                    "admin",                // dni
                    "Admin",                // nombre
                    "PPVA",                 // apellidos
                    "600000000",            // telefono
                    java.time.LocalDate.of(1990, 1, 1), // fechaNacimiento
                    "Calle Mayor 1",        // direccion
                    "admin@ppva.com",       // email
                    "admin",                // contrasenya
                    true,                   // activo
                    java.time.LocalDate.now(), // fechaNombramiento
                    java.time.LocalDate.now().plusYears(1) // fechaCese
            );

            listaUsuarios.anyadirUsuario(adminMaestro);
            miLibreria.Ficheros.escribeObjUsuarios(listaUsuarios);
        }
    }

    @FXML
    private void iniciarsesionButtonClicked() {
        try {
            String user = usuarioTextField.getText();
            String pass = contrasenaTextField.getText();

            // 1. Validación de campos vacíos
            if (user.isEmpty() || pass.isEmpty()) {
                throw new Exception("Debes rellenar todos los campos.");
            }

            // 2. Validación "Hardcoded" original (opcional, puedes quitarla)
            if (user.equals("admin") && pass.equals("1234")) {
                abrirPantallaPrincipal();
                return;
            }

            // 3. Validación real contra la lista de usuarios
            validarUsuarioReal(user, pass);

        } catch (Exception e) {
            mostrarAlerta("Error de Acceso", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void validarUsuarioReal(String dni, String pass) throws Exception {
        Usuario usu = listaUsuarios.buscarUsuDni(dni);

        if (usu != null && usu.getContrasenya().equals(pass)) {
            // Verificar si el usuario está activo
            if (!usu.isActivo()) {
                throw new Exception("Tu cuenta ha sido desactivada por el administrador.");
            }

            // Guardar el usuario en la sesión global
            HelloApplication.usuarioLogueado = usu;

            if (usu instanceof Administrador) {
                mostrarAlerta("Bienvenido", "Sesión iniciada como Administrador.", Alert.AlertType.INFORMATION);
            } else {
                mostrarAlerta("Bienvenido", "Sesión iniciada como Cliente.", Alert.AlertType.INFORMATION);
            }

            abrirPantallaPrincipal();
        } else {
            throw new Exception("Usuario o contraseña incorrectos.");
        }
    }

    @FXML
    private void registrateButtonClicked() {
        try {
            cambiarEscena("registro-view.fxml", "Registro de Usuario");
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo cargar la pantalla de registro.", Alert.AlertType.ERROR);
        }
    }

    private void abrirPantallaPrincipal() throws IOException {
        cambiarEscena("principal-view.fxml", "PPVA - Pantalla Principal");
    }

    private void cambiarEscena(String fxml, String titulo) throws IOException {
        Stage stage = (Stage) usuarioTextField.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
        Scene scene = new Scene(loader.load());
        stage.setTitle(titulo);
        stage.setScene(scene);
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}