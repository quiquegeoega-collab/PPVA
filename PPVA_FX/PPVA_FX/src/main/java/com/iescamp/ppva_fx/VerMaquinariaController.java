package com.iescamp.ppva_fx;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import DAO.Articulo;
import DAO.EquipoMaquinaria;
import listas.ListaArticulos;
import miLibreria.Ficheros;
import usuarios.Administrador;

public class VerMaquinariaController {

    @FXML private TextField nombreArticuloField;
    @FXML private TextField precioArticuloField;
    @FXML private Label contadorLabel;
    @FXML private TextField txtCodigo, txtMarca, txtEstado, txtPotencia, txtEnergia;

    // Botones para control de permisos
    @FXML private Button btnDarAlta, btnDarBaja, btnModificar;

    private ListaArticulos listaArticulos;
    private int indiceActual = 0;

    @FXML
    public void initialize() {
        listaArticulos = new ListaArticulos();
        Ficheros.cargaArticulos(listaArticulos);

        if (listaArticulos.totalArticulos() > 0) {
            indiceActual = 0;
            mostrarArticulo();
            actualizarContador();
        } else {
            contadorLabel.setText("0 / 0");
        }

        // --- CONTROL DE PERMISOS ---
        if (!(HelloApplication.usuarioLogueado instanceof Administrador)) {
            if (btnDarAlta != null) btnDarAlta.setVisible(false);
            if (btnDarBaja != null) btnDarBaja.setVisible(false);
            if (btnModificar != null) btnModificar.setVisible(false);
        }
    }

    private void actualizarContador() {
        int total = listaArticulos.totalArticulos();
        int actual = (total > 0) ? indiceActual + 1 : 0;
        contadorLabel.setText(actual + " / " + total);
    }

    // MÉTODOS DE NAVEGACIÓN
    @FXML
    private void siguienteArticulo() {
        if (indiceActual < listaArticulos.totalArticulos() - 1) {
            indiceActual++;
            mostrarArticulo();
        }
    }

    @FXML
    private void anteriorArticulo() {
        if (indiceActual > 0) {
            indiceActual--;
            mostrarArticulo();
        }
    }

    private void mostrarArticulo() {
        Articulo art = listaArticulos.getArticuloPos(indiceActual);
        if (art != null) {
            nombreArticuloField.setText(art.getNombre());
            precioArticuloField.setText(String.valueOf(art.getCredito()));
            txtCodigo.setText(String.valueOf(art.getCodArticulo()));
            txtMarca.setText(art.getMarca());
            txtEstado.setText(String.valueOf(art.getEstado()));

            if (art instanceof EquipoMaquinaria) {
                EquipoMaquinaria maq = (EquipoMaquinaria) art;
                txtPotencia.setText(String.valueOf(maq.getPotencia()));
                txtEnergia.setText(String.valueOf(maq.getEnergia()));
            }
            contadorLabel.setText((indiceActual + 1) + " / " + listaArticulos.totalArticulos());
        }
    }

    // GESTIÓN DE ARTÍCULOS
    @FXML
    private void darBaja() {
        Articulo art = listaArticulos.getArticuloPos(indiceActual);
        if (art != null) {
            // Regla de negocio: No dar de baja si está ENUSO
            if (art.getEstado() == tablas.TipoEstado.ENUSO) {
                mostrarAlerta("Error de Baja", "No se puede dar de baja un artículo que está en uso.", Alert.AlertType.ERROR);
            } else {
                art.setEstado(tablas.TipoEstado.FUERASERVICIO);
                // Persistencia tras cambio de estado
                Ficheros.escribeObjArticulos(listaArticulos);
                mostrarArticulo();
                mostrarAlerta("Éxito", "Artículo marcado como FUERA DE SERVICIO y guardado.", Alert.AlertType.INFORMATION);
            }
        }
    }

    @FXML
    private void darAlta() {
        try {
            // Validación de campos obligatorios para control de errores
            if (txtCodigo.getText().isEmpty() || nombreArticuloField.getText().isEmpty()) {
                throw new IllegalArgumentException("El código y el nombre son obligatorios.");
            }

            EquipoMaquinaria nuevaMaq = new EquipoMaquinaria(
                    Integer.parseInt(txtCodigo.getText()),
                    nombreArticuloField.getText(),
                    txtMarca.getText(),
                    "",
                    Integer.parseInt(precioArticuloField.getText()),
                    "",
                    tablas.TipoEstado.DISPONIBLE,
                    txtEstado.getText(),
                    Float.parseFloat(txtPotencia.getText()),
                    Float.parseFloat(txtEnergia.getText())
            );

            if (listaArticulos.anyadirArticulo(nuevaMaq)) {
                // Guardar en fichero tras el alta
                Ficheros.escribeObjArticulos(listaArticulos);
                mostrarAlerta("Éxito", "Maquinaria añadida y guardada correctamente.", Alert.AlertType.INFORMATION);
                indiceActual = listaArticulos.totalArticulos() - 1;
                mostrarArticulo();
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Error de Formato", "Código, Crédito, Potencia y Energía deben ser números.", Alert.AlertType.WARNING);
        } catch (IllegalArgumentException e) {
            mostrarAlerta("Datos incompletos", e.getMessage(), Alert.AlertType.WARNING);
        }
    }

    @FXML
    public void modificarArticulo(ActionEvent actionEvent) {
        Articulo art = listaArticulos.getArticuloPos(indiceActual);
        if (art != null) {
            try {
                art.setNombre(nombreArticuloField.getText());
                art.setMarca(txtMarca.getText());
                art.setCredito(Integer.parseInt(precioArticuloField.getText()));

                if (art instanceof EquipoMaquinaria) {
                    EquipoMaquinaria maq = (EquipoMaquinaria) art;
                    maq.setPotencia(Float.parseFloat(txtPotencia.getText()));
                    maq.setEnergia(Float.parseFloat(txtEnergia.getText()));
                }
                // Guardar cambios en el fichero
                Ficheros.escribeObjArticulos(listaArticulos);
                mostrarAlerta("Actualización", "Datos modificados y guardados correctamente.", Alert.AlertType.INFORMATION);
                mostrarArticulo();
            } catch (NumberFormatException e) {
                mostrarAlerta("Error", "Revisa que los campos numéricos sean correctos.", Alert.AlertType.ERROR);
            }
        }
    }

    // MÉTODOS DE NAVEGACIÓN ENTRE ESCENAS
    @FXML
    private void irALogin() {
        try {
            HelloApplication.cambiarEscena("inicioSesion-view.fxml", "PPVA - Iniciar Sesión");
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo cargar la pantalla de login.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void irAPrincipal() {
        try {
            HelloApplication.cambiarEscena("principal-view.fxml", "PPVA - Inicio");
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo volver a la pantalla principal.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void reservarArticulo() {
        if (HelloApplication.usuarioLogueado == null) {
            mostrarAlerta("No identificado", "Debes hacer login para reservar.", Alert.AlertType.WARNING);
            irALogin();
        } else {
            Articulo art = listaArticulos.getArticuloPos(indiceActual);
            if (art != null && art.getEstado() == tablas.TipoEstado.DISPONIBLE) {
                // 1. Cambiar estado del artículo
                art.setEstado(tablas.TipoEstado.ENUSO);
                // 2. Persistencia
                Ficheros.escribeObjArticulos(listaArticulos);

                mostrarArticulo();
                mostrarAlerta("Éxito", "Reserva completada para: " + art.getNombre(), Alert.AlertType.INFORMATION);
            } else {
                mostrarAlerta("Error", "El artículo no está disponible para reserva.", Alert.AlertType.ERROR);
            }
        }
    }

    // --- MÉTODOS AUXILIARES ---
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    @FXML
    private void prepararNuevoArticulo() {
        nombreArticuloField.clear();
        precioArticuloField.clear();
        txtCodigo.clear();
        txtMarca.clear();
        txtEstado.clear();
        txtPotencia.clear();
        txtEnergia.clear();
        txtCodigo.requestFocus();
    }

    @FXML
    public void irAlPrimero(ActionEvent actionEvent) {
        if (listaArticulos.totalArticulos() > 0) {
            indiceActual = 0;
            mostrarArticulo();
        }
    }

    @FXML
    public void irAlUltimo(ActionEvent actionEvent) {
        if (listaArticulos.totalArticulos() > 0) {
            indiceActual = listaArticulos.totalArticulos() - 1;
            mostrarArticulo();
        }
    }

    @FXML
    private void mostrarSobrePPVA() {
        mostrarAlerta("Sobre PPVA",
                "Plataforma de Préstamo entre Vecinos Asociados.\n" +
                        "Gestión de artículos No Fungibles.\n" +
                        "Versión 2026.", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void consultarPorCodigo() {
        try {
            String codigoBusqueda = txtCodigo.getText();
            if (codigoBusqueda.isEmpty()) {
                throw new Exception("Introduce un código para buscar.");
            }

            int cod = Integer.parseInt(codigoBusqueda);
            int pos = listaArticulos.buscarArticulo(cod);

            if (pos != -1) {
                indiceActual = pos;
                mostrarArticulo();
            } else {
                mostrarAlerta("Sin resultados", "No se encontró ningún artículo con ese código.", Alert.AlertType.WARNING);
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "El código debe ser un número.", Alert.AlertType.ERROR);
        } catch (Exception e) {
            mostrarAlerta("Atención", e.getMessage(), Alert.AlertType.WARNING);
        }
    }
    @FXML
    private void btnAltaClick() {
        try {
            String codigo = txtCodigo.getText();
            String nombre = nombreArticuloField.getText();
            float precio = Float.parseFloat(precioArticuloField.getText());
            float potencia = Float.parseFloat(txtPotencia.getText());

            Articulo nuevoArticulo = new EquipoMaquinaria(codigo, nombre, precio, potencia);

            listaArticulos.anyadirArticulo(nuevoArticulo);
            Ficheros.escribeObjArticulos(listaArticulos);

            System.out.println("¡Guardado! El archivo articulos.dat se ha creado.");

        } catch (NumberFormatException e) {
            System.out.println("Error: Asegúrate de que precio y potencia sean números.");
        }
    }
}