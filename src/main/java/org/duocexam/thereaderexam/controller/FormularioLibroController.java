package org.duocexam.thereaderexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.VBox;
import org.duocexam.thereaderexam.model.EstadoLibro;
import org.duocexam.thereaderexam.model.Libro;
import org.duocexam.thereaderexam.model.TapaBlanda;
import org.duocexam.thereaderexam.model.TapaDura;

public class FormularioLibroController {

    private static final String VISTA_FORMULARIO_LIBRO = "/org/duocexam/thereaderexam/formulario-libro-view.fxml";

    private static final String FORMATO_TAPA_BLANDA = "Tapa blanda";
    private static final String FORMATO_TAPA_DURA = "Tapa dura";

    // Valores
    private static final String TIPO_BOLSILLO = "BOLSILLO";
    private static final String TIPO_CLASICO = "CLASICO";
    private static final String TIPO_EDICION_ESPECIAL = "EDICION ESPECIAL";

    // Título del formulario
    @FXML private Label lblTitulo;

    // Datos generales
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtAutor;
    @FXML private TextField txtEditorial;
    @FXML private TextField txtStock;
    @FXML private ComboBox<String> cmbFormato;

    // Tapa blanda
    @FXML private VBox seccionTapaBlanda;
    @FXML private ComboBox<String> cmbTipoBlanda;
    @FXML private ComboBox<String> cmbPlastificado;
    @FXML private CheckBox chkDescuentoBolsillo;

    // Tapa dura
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
        cmbFormato.getItems().setAll(FORMATO_TAPA_BLANDA, FORMATO_TAPA_DURA);

        cmbTipoBlanda.getItems().setAll(TIPO_BOLSILLO, TIPO_CLASICO);
        cmbPlastificado.getItems().setAll("MATE", "BRILLANTE", "SIN LAMINAR");

        cmbTipoDura.getItems().setAll(TIPO_CLASICO, TIPO_EDICION_ESPECIAL);
        cmbCubierta.getItems().setAll("SI", "NO");


        txtStock.setTextFormatter(new TextFormatter<String>(
                cambio -> cambio.getControlNewText().matches("\\d{0,5}") ? cambio : null));


        mostrarSeccion(seccionTapaBlanda, false);
        mostrarSeccion(seccionTapaDura, false);


        chkDescuentoBolsillo.setDisable(true);
        chkDescuentoClasico.setDisable(true);


        cmbFormato.valueProperty().addListener((obs, anterior, nuevo) -> {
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
            }
        });


        cmbTipoBlanda.valueProperty().addListener((obs, anterior, nuevo) -> {
            boolean aplica = TIPO_BOLSILLO.equals(nuevo);
            chkDescuentoBolsillo.setDisable(!aplica);
            chkDescuentoBolsillo.setSelected(aplica);
        });


        cmbTipoDura.valueProperty().addListener((obs, anterior, nuevo) -> {
            boolean aplica = TIPO_CLASICO.equals(nuevo);
            chkDescuentoClasico.setDisable(!aplica);
            chkDescuentoClasico.setSelected(aplica);
        });
    }



    public void setLibroAEditar(Libro libro) {
        this.libroEnEdicion = libro;

        if (lblTitulo != null) {
            lblTitulo.setText("Editar Libro");
        }

        txtCodigo.setText(libro.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(libro.getNombre());
        txtAutor.setText(libro.getAutor());
        txtEditorial.setText(libro.getEditorial());
        txtStock.setText(String.valueOf(libro.getStock()));

        if (libro instanceof TapaBlanda tb) {
            cmbFormato.setValue(FORMATO_TAPA_BLANDA);
            cmbTipoBlanda.setValue(tb.getTipo());
            cmbPlastificado.setValue(tb.getPlastificado());

            chkDescuentoBolsillo.setSelected(tb.isDescuentoBolsilloActivo());
        } else if (libro instanceof TapaDura td) {
            cmbFormato.setValue(FORMATO_TAPA_DURA);
            cmbTipoDura.setValue(td.getTipo());
            cmbCubierta.setValue(td.getCubierta());
            chkDescuentoClasico.setSelected(td.isDescuentoClasicoActivo());
        }

        cmbFormato.setDisable(true);
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");

        try {

            Libro validado = construirLibroDesdeFormulario();

            if (libroEnEdicion == null) {
                libroCreado = validado;
            } else {

                aplicarCambios(libroEnEdicion, validado);
                libroCreado = libroEnEdicion;
            }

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
        return libroCreado;
    }

    private Libro construirLibroDesdeFormulario() {
        String codigo = txtCodigo.getText().strip().toUpperCase();
        String nombre = txtNombre.getText();
        String autor = txtAutor.getText();
        String editorial = txtEditorial.getText();
        int stock = parsearStock(txtStock.getText());


        EstadoLibro estado = stock > 0 ? EstadoLibro.DISPONIBLE : EstadoLibro.AGOTADO;

        String formato = cmbFormato.getValue();
        if (formato == null) {
            throw new IllegalArgumentException("Debe seleccionar el formato del libro.");
        }

        if (FORMATO_TAPA_BLANDA.equals(formato)) {
            TapaBlanda libro = new TapaBlanda(codigo, nombre, autor, editorial, stock, estado,
                    cmbTipoBlanda.getValue(), cmbPlastificado.getValue());

            libro.setDescuentoBolsilloActivo(chkDescuentoBolsillo.isSelected());
            return libro;
        }

        TapaDura libro = new TapaDura(codigo, nombre, autor, editorial, stock, estado,
                cmbTipoDura.getValue(), cmbCubierta.getValue());
        libro.setDescuentoClasicoActivo(chkDescuentoClasico.isSelected());
        return libro;
    }

    private void aplicarCambios(Libro original, Libro validado) {
        original.setNombre(validado.getNombre());
        original.setAutor(validado.getAutor());
        original.setEditorial(validado.getEditorial());
        original.setStock(validado.getStock());


        if (original.getStock() == 0 && original.getEstado() != EstadoLibro.AGOTADO) {
            original.setEstado(EstadoLibro.AGOTADO);
        } else if (original.getStock() > 0 && original.getEstado() == EstadoLibro.AGOTADO) {
            original.setEstado(EstadoLibro.DISPONIBLE);
        }

        if (original instanceof TapaBlanda blandaOriginal && validado instanceof TapaBlanda blandaNueva) {
            blandaOriginal.setTipo(blandaNueva.getTipo());
            blandaOriginal.setPlastificado(blandaNueva.getPlastificado());
            blandaOriginal.setDescuentoBolsilloActivo(blandaNueva.isDescuentoBolsilloActivo());
        } else if (original instanceof TapaDura duraOriginal && validado instanceof TapaDura duraNueva) {
            duraOriginal.setTipo(duraNueva.getTipo());
            duraOriginal.setCubierta(duraNueva.getCubierta());
            duraOriginal.setDescuentoClasicoActivo(duraNueva.isDescuentoClasicoActivo());
        }
    }


    private void mostrarSeccion(VBox seccion, boolean mostrar) {
        seccion.setVisible(mostrar);
        seccion.setManaged(mostrar);
    }

    private int parsearStock(String texto) {
        try {
            return Integer.parseInt(texto.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El stock debe ser un número entero.");
        }
    }

    private void cerrar() {
        btnCancelar.getScene().getWindow().hide();
    }
}