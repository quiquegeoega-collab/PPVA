package com.iescamp.ppva_fx;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.stage.Stage;
import java.io.IOException;
import usuarios.Administrador; // Importante para validar roles

public class PrincipalController {

    @FXML
    private Label txtPreguntasFrecuentes;

    @FXML
    private Label txtQuienesSomos;

    @FXML
    private Label txtTrabajaConNosotros;

    @FXML
    private Label txtEstadoPedido;

    @FXML
    private MenuBar empleadoMenuBar, clienteMenuBar;

    @FXML
    private Menu administradorMenu;

    private boolean tienePrivilegios;

    private boolean isEmpleado;

    // CONSTRUCTOR

    public PrincipalController() {
        this.tienePrivilegios = false;
        this.isEmpleado = false;
    }

    // INICIALIZACIÓN

    @FXML
    public void initialize() {
        // Vinculamos los privilegios al usuario que realmente inició sesión
        if (HelloApplication.usuarioLogueado instanceof Administrador) {
            this.tienePrivilegios = true;
            this.isEmpleado = true; // El administrador suele ver el menú de gestión
        }

        // Ejecutamos la lógica de visibilidad inicial
        actualizarInterfaz();
    }

    // NUEVOS MÉTODOS (SETTERS) PARA PRIVILEGIOS

    public void setPrivilegios(boolean tienePrivilegios) {
        this.tienePrivilegios = tienePrivilegios;
        actualizarInterfaz();
    }

    public void setEsEmpleado(boolean esEmpleado) {
        this.isEmpleado = esEmpleado;
        actualizarInterfaz();
    }

    private void actualizarInterfaz() {
        if (administradorMenu != null) {
            administradorMenu.setVisible(tienePrivilegios);
        }

        if (empleadoMenuBar != null && clienteMenuBar != null) {
            empleadoMenuBar.setVisible(isEmpleado);
            clienteMenuBar.setVisible(!isEmpleado);
        }
    }

    // NAVEGACIÓN

    @FXML
    private void abrirVerMaquinaria() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("verMaquinaria-view.fxml"));
            Scene scene = new Scene(loader.load());

            // Si txtEstadoPedido sigue dando problemas, usa cualquier otro Label que SI exista
            Stage stage = (Stage) txtQuienesSomos.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("PPVA - Consulta de Artículos");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void abrirVerClientes() {
        // Verificamos si el usuario logueado tiene permisos de Administrador
        if (HelloApplication.usuarioLogueado instanceof Administrador) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("verClientes-view.fxml"));
                Scene scene = new Scene(loader.load());
                Stage stage = (Stage) txtEstadoPedido.getScene().getWindow();
                stage.setScene(scene);
                stage.setTitle("PPVA - Gestión de Clientes");
            } catch (IOException e) {
                mostrarAlerta("Error", "No se pudo cargar la pantalla de clientes.", Alert.AlertType.ERROR);
            }
        } else {
            mostrarAlerta("Acceso Denegado", "No tienes permisos para gestionar clientes.", Alert.AlertType.WARNING);
        }
    }

    // --- MÉTODO AUXILIAR PARA ALERTAS ---

    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    @FXML
    protected void txtPreguntasFrecuentesMouseEntered() {
        txtPreguntasFrecuentes.setUnderline(true);
    }

    @FXML
    protected void txtQuienesSomosMouseEntered() {
        txtQuienesSomos.setUnderline(true);
    }

    @FXML
    protected void txtTrabajaConNosotrosMouseEntered() {
        txtTrabajaConNosotros.setUnderline(true);
    }

    @FXML
    protected void txtEstadoPedidoMouseEntered() {
        txtEstadoPedido.setUnderline(true);
    }

    @FXML
    protected void txtPreguntasFrecuentesMouseExited() {
        txtPreguntasFrecuentes.setUnderline(false);
    }

    @FXML
    protected void txtQuienesSomosMouseExited() {
        txtQuienesSomos.setUnderline(false);
    }

    @FXML
    protected void txtTrabajaConNosotrosMouseExited() {
        txtTrabajaConNosotros.setUnderline(false);
    }

    @FXML
    protected void txtEstadoPedidoMouseExited() {
        txtEstadoPedido.setUnderline(false);
    }
}