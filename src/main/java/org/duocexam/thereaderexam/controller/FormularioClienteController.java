package org.duocexam.thereaderexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.duocexam.thereaderexam.model.Cliente;

public class FormularioClienteController {

    private static final String VISTA_FORMULARIO_CLIENTE = "/org/duocexam/thereaderexam/formulario-cliente-view.fxml";

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Label lblError;

    // Cliente resultante (null si el usuario canceló)
    private Cliente clienteCreado;

    @FXML
    private void initialize() {
        lblError.setText("");
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");

        try {
            clienteCreado = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText().strip());

            cerrar();

        } catch (IllegalArgumentException e) {
            clienteCreado = null;
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        clienteCreado = null;
        cerrar();
    }

    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    private void cerrar() {
        txtRut.getScene().getWindow().hide();
    }
}