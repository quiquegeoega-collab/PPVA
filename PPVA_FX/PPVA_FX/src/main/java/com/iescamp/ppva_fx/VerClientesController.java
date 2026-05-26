package com.iescamp.ppva_fx;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import listas.ListaUsuarios;
import usuarios.Usuario;
import miLibreria.Ficheros;

public class VerClientesController {
    @FXML private TextField txtDni;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEmail;
    @FXML private Label contadorLabel;

    private ListaUsuarios listaUsuarios;
    private int indiceActual = 0;

    @FXML
    public void initialize() {
        listaUsuarios = new ListaUsuarios();
        Ficheros.cargaUsuarios(listaUsuarios); // Carga persistente
        mostrarUsuario();
    }

    @FXML
    private void siguiente() {
        if (indiceActual < listaUsuarios.totalUsuarios() - 1) {
            indiceActual++;
            mostrarUsuario();
        }
    }

    @FXML
    private void anterior() {
        if (indiceActual > 0) {
            indiceActual--;
            mostrarUsuario();
        }
    }

    private void mostrarUsuario() {
        if (listaUsuarios.totalUsuarios() > 0) {
            Usuario user = listaUsuarios.getUsuarioPos(indiceActual);
            if (user != null) {
                txtDni.setText(user.getDni());
                txtNombre.setText(user.getNombre());
                txtEmail.setText(user.getEmail());
                // El contadorLabel es un requisito para la navegación visual
                contadorLabel.setText((indiceActual + 1) + " / " + listaUsuarios.totalUsuarios());
            }
        } else {
            contadorLabel.setText("No hay usuarios");
        }
    }

    @FXML
    private void darBajaCliente() {
        Usuario user = listaUsuarios.getUsuarioPos(indiceActual);
        if (user != null) {
            user.setActivo(false); // Baja lógica: marcar como no activo
            Ficheros.escribeObjUsuarios(listaUsuarios); // Persistencia obligatoria
            mostrarAlerta("Baja Confirmada", "El cliente ha sido desactivado.", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void buscarPorDni() {
        String dniBusqueda = txtDni.getText();
        if (dniBusqueda != null && !dniBusqueda.isEmpty()) {
            int pos = listaUsuarios.buscarUsuarioPos(dniBusqueda); // Usa el método que añadimos a la lista
            if (pos != -1) {
                indiceActual = pos;
                mostrarUsuario();
            } else {
                mostrarAlerta("Búsqueda", "No se encontró ningún usuario con DNI: " + dniBusqueda, Alert.AlertType.WARNING);
            }
        }
    }

    @FXML
    private void irAPrincipal() {
        try {
            HelloApplication.cambiarEscena("principal-view.fxml", "PPVA - Inicio");
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo cargar la pantalla principal", Alert.AlertType.ERROR);
        }
    }

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}