package org.duocexam.thereaderexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import org.duocexam.thereaderexam.model.Cliente;

public class FormularioClienteController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private Label lblError;

    private Cliente clienteCreado;

    @FXML
    private void initialize() {

        lblError.setText("");
        lblError.setWrapText(true);

        txtRut.setPromptText("Ej: 12.345.678-5");

        txtTelefono.setPromptText("9 dígitos");

        txtTelefono.setTextFormatter(new TextFormatter<String>(
                cambio -> cambio.getControlNewText()
                        .matches("[0-9]{0,9}")
                        ? cambio : null));
    }

    @FXML
    private void onGuardar() {

        lblError.setText("");

        try {

            clienteCreado = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText()
            );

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

        return clienteCreado == null
                ? null
                : clienteCreado.copiar();
    }

    private void cerrar() {

        txtRut.getScene().getWindow().hide();
    }
}