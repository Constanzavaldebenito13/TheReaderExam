package org.duocexam.thereaderexam.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.duocexam.thereaderexam.model.Cliente;
import org.duocexam.thereaderexam.model.EstadoLibro;
import org.duocexam.thereaderexam.model.Libro;

public class MainController {
    private static final String VISTA_FORMULARIO = "/org/duocexam/thereaderexam/main-view.fxml";
    private static final String TODOS_LOS_TIPOS = "Todos";
    private static final String TODOS_LOS_ESTADOS = "Todos los estados";



    //Buscador

    @FXML private Label indicadorLabel;
    @FXML private TextField buscarText;
    @FXML private ComboBox<String> filtroTipoBox;
    @FXML private ComboBox<String> filtroEstadoBox;
    @FXML private Button limpiarButton;


    //Información del libro

    @FXML private TextArea infoText;


    //Estado
    @FXML private Button AvanzarEstadoBtn;

    //Venta
    @FXML private Label unidadesLabel;
    @FXML private Spinner<Integer> unidadesSpinner;
    @FXML private Button venderButton;

    //Table view

    @FXML private TableView<Libro> tblLibros;
    @FXML private TableColumn<Libro,String> codigoCol;
    @FXML private TableColumn<Libro,String> nombreCol;
    @FXML private TableColumn<Libro,String> autorCol;
    @FXML private TableColumn<Libro,String> editorialCol;
    @FXML private TableColumn<Libro,Number> stockCol;
    @FXML private TableColumn<Libro, EstadoLibro> estadoCol;
    @FXML private TableColumn<Libro, Cliente> clienteCol;
    @FXML private TableColumn<Libro,Number> precioCol;

    //Nuevo libro

    @FXML private Button nuevoLibroButton;

    //Editar

    @FXML private Button editarButton;

    //Eliminar

    @FXML private Button eliminarButton;

    //Datos extra

    @FXML private Label lblMensaje;
    @FXML private Label lblResumen;

    @FXML
    private void initialize() {

    }













































































}
