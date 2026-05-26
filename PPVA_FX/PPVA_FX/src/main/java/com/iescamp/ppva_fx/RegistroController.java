package com.iescamp.ppva_fx;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

public class RegistroController {

    @FXML private TextField dniTextField;
    @FXML private TextField nombreTextField;
    @FXML private TextField apellidosTextField;
    @FXML private TextField emailTextField;
    @FXML private TextField telefonoTextField;
    @FXML private TextField direccionTextField;
    @FXML private TextField contrasenaTextField;
    @FXML private DatePicker fechaNacimientoDatePicker;

    /**
     * Este método se ejecuta cuando el usuario pulsa el botón "Registrarse"
     */
    @FXML
    private void registrarseButtonAction() {
        try {
            // 1. Control de errores de usuario
            if (dniTextField.getText().isEmpty() || nombreTextField.getText().isEmpty() || contrasenaTextField.getText().isEmpty()) {
                throw new Exception("DNI, Nombre y Contraseña son campos obligatorios.");
            }

            // 2. Aquí es donde llamarías a tu lógica de negocio (ListaUsuarios)
            // Ejemplo: listaUsuarios.añadir(new Cliente(...));
            System.out.println("Intentando registrar a: " + nombreTextField.getText());

            // 3. Si todo va bien, mostramos mensaje de éxito
            mostrarAlerta("Registro Completado", "El usuario se ha guardado con éxito.", Alert.AlertType.INFORMATION);

        } catch (Exception e) {
            // 4. Captura de cualquier error y muestra al usuario
            mostrarAlerta("Error en los datos", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    /**
     * Método auxiliar para mostrar ventanas emergentes de aviso
     */
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}