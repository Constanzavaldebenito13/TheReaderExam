package org.duocexam.thereaderexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;

import org.duocexam.thereaderexam.model.EstadoLibro;
import org.duocexam.thereaderexam.model.Libro;
import org.duocexam.thereaderexam.model.TapaBlanda;
import org.duocexam.thereaderexam.model.TapaDura;

import java.util.Locale;

public class FormularioLibroController {

    private static final String FORMATO_TAPA_BLANDA = "Tapa blanda";
    private static final String FORMATO_TAPA_DURA = "Tapa dura";

    private static final String TIPO_BOLSILLO = "BOLSILLO";
    private static final String TIPO_CLASICO = "CLASICO";
    private static final String TIPO_EDICION_ESPECIAL = "EDICION ESPECIAL";

    @FXML private Label lblTitulo;

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtAutor;
    @FXML private TextField txtEditorial;
    @FXML private TextField txtStock;

    @FXML private ComboBox<String> cmbFormato;

    @FXML private VBox seccionTapaBlanda;
    @FXML private ComboBox<String> cmbTipoBlanda;
    @FXML private ComboBox<String> cmbPlastificado;
    @FXML private CheckBox chkDescuentoBolsillo;

    @FXML private VBox seccionTapaDura;
    @FXML private ComboBox<String> cmbTipoDura;
    @FXML private ComboBox<String> cmbCubierta;
    @FXML private CheckBox chkDescuentoClasico;

    @FXML private Label lblError;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private Libro libroCreado;
    private Libro libroEnEdicion;

    @FXML
    private void initialize() {

        cmbFormato.getItems().setAll(
                FORMATO_TAPA_BLANDA,
                FORMATO_TAPA_DURA);

        cmbTipoBlanda.getItems().setAll(
                TIPO_BOLSILLO,
                TIPO_CLASICO);

        cmbPlastificado.getItems().setAll(
                "MATE", "BRILLANTE", "SIN LAMINAR");

        cmbTipoDura.getItems().setAll(
                TIPO_CLASICO,
                TIPO_EDICION_ESPECIAL);

        cmbCubierta.getItems().setAll("SI", "NO");

        txtStock.setTextFormatter(new TextFormatter<String>(
                cambio -> cambio.getControlNewText()
                        .matches("[0-9]{0,5}")
                        ? cambio : null));

        txtCodigo.setPromptText("Ej: TRD101");

        mostrarSeccion(seccionTapaBlanda, false);
        mostrarSeccion(seccionTapaDura, false);

        lblError.setText("");
        lblError.setWrapText(true);

        btnGuardar.setDefaultButton(true);
        btnCancelar.setCancelButton(true);

        // Descuentos automáticos de solo lectura.

        chkDescuentoBolsillo.setDisable(true);
        chkDescuentoClasico.setDisable(true);

        chkDescuentoBolsillo.setMinWidth(24);
        chkDescuentoClasico.setMinWidth(24);

        chkDescuentoBolsillo.setTooltip(
                new Tooltip("Descuento automático según el tipo."));

        chkDescuentoClasico.setTooltip(
                new Tooltip("Descuento automático según el tipo."));

        cmbFormato.valueProperty().addListener(
                (obs, anterior, nuevo) -> {

                    boolean blanda = FORMATO_TAPA_BLANDA.equals(nuevo);
                    boolean dura = FORMATO_TAPA_DURA.equals(nuevo);

                    mostrarSeccion(seccionTapaBlanda, blanda);
                    mostrarSeccion(seccionTapaDura, dura);

                    if (!blanda) {

                        cmbTipoBlanda.setValue(null);
                        cmbPlastificado.setValue(null);
                    }

                    if (!dura) {

                        cmbTipoDura.setValue(null);
                        cmbCubierta.setValue(null);
                    }

                    if (blanda) {

                        txtStock.setPromptText("0 a 2000");

                    } else if (dura) {

                        txtStock.setPromptText("0 a 1000");

                    } else {

                        txtStock.setPromptText("Seleccione un formato");
                    }
                });

        cmbTipoBlanda.valueProperty().addListener(
                (obs, anterior, nuevo) ->
                        chkDescuentoBolsillo.setSelected(
                                TIPO_BOLSILLO.equals(nuevo)));

        cmbTipoDura.valueProperty().addListener(
                (obs, anterior, nuevo) ->
                        chkDescuentoClasico.setSelected(
                                TIPO_CLASICO.equals(nuevo)));
    }

    public void setLibroAEditar(Libro libro) {

        if (libro == null) {

            throw new IllegalArgumentException(
                    "Debe indicar el libro que desea editar.");
        }

        libroEnEdicion = libro.copiar();

        lblTitulo.setText("Editar Libro");

        txtCodigo.setText(libro.getCodigo());
        txtNombre.setText(libro.getNombre());
        txtAutor.setText(libro.getAutor());
        txtEditorial.setText(libro.getEditorial());
        txtStock.setText(String.valueOf(libro.getStock()));

        if (libro instanceof TapaBlanda blanda) {

            cmbFormato.setValue(FORMATO_TAPA_BLANDA);
            cmbTipoBlanda.setValue(blanda.getTipo());
            cmbPlastificado.setValue(blanda.getPlastificado());

        } else if (libro instanceof TapaDura dura) {

            cmbFormato.setValue(FORMATO_TAPA_DURA);
            cmbTipoDura.setValue(dura.getTipo());
            cmbCubierta.setValue(dura.getCubierta());
        }

        txtCodigo.setDisable(true);
        cmbFormato.setDisable(true);
    }

    @FXML
    private void onGuardar() {

        lblError.setText("");

        try {

            libroCreado = construirLibroDesdeFormulario();

            cerrar();

        } catch (IllegalArgumentException | IllegalStateException e) {

            libroCreado = null;

            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {

        libroCreado = null;

        cerrar();
    }

    public Libro getLibroCreado() {

        return libroCreado == null ? null : libroCreado.copiar();
    }

    private Libro construirLibroDesdeFormulario() {

        String codigo = txtCodigo.getText()
                .strip().toUpperCase(Locale.ROOT);

        String nombre = txtNombre.getText();
        String autor = txtAutor.getText();
        String editorial = txtEditorial.getText();

        int stock = parsearStock(txtStock.getText());

        String formato = cmbFormato.getValue();

        if (formato == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar el formato del libro.");
        }

        // La edición se realiza sobre una copia independiente.

        if (libroEnEdicion != null) {

            Libro cambios = libroEnEdicion.copiar();

            cambios.setNombre(nombre);
            cambios.setAutor(autor);
            cambios.setEditorial(editorial);
            cambios.setStock(stock);

            if (cambios instanceof TapaBlanda blanda) {

                blanda.setTipo(cmbTipoBlanda.getValue());
                blanda.setPlastificado(cmbPlastificado.getValue());

            } else if (cambios instanceof TapaDura dura) {

                dura.setTipo(cmbTipoDura.getValue());
                dura.setCubierta(cmbCubierta.getValue());
            }

            return cambios;
        }

        EstadoLibro estado = stock > 0
                ? EstadoLibro.DISPONIBLE
                : EstadoLibro.AGOTADO;

        if (FORMATO_TAPA_BLANDA.equals(formato)) {

            return new TapaBlanda(
                    codigo,
                    nombre,
                    autor,
                    editorial,
                    stock,
                    estado,
                    cmbTipoBlanda.getValue(),
                    cmbPlastificado.getValue()
            );
        }

        if (FORMATO_TAPA_DURA.equals(formato)) {

            return new TapaDura(
                    codigo,
                    nombre,
                    autor,
                    editorial,
                    stock,
                    estado,
                    cmbTipoDura.getValue(),
                    cmbCubierta.getValue()
            );
        }

        throw new IllegalArgumentException(
                "El formato del libro no es válido.");
    }

    private void mostrarSeccion(VBox seccion, boolean mostrar) {

        seccion.setVisible(mostrar);
        seccion.setManaged(mostrar);
    }

    private int parsearStock(String texto) {

        try {

            return Integer.parseInt(texto.strip());

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "El stock debe ser un número entero.");
        }
    }

    private void cerrar() {

        btnCancelar.getScene().getWindow().hide();
    }
}