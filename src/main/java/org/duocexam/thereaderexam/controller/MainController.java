package org.duocexam.thereaderexam.controller;

import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.duocexam.thereaderexam.model.Cliente;
import org.duocexam.thereaderexam.model.EstadoLibro;
import org.duocexam.thereaderexam.model.Libro;
import org.duocexam.thereaderexam.model.TapaBlanda;
import org.duocexam.thereaderexam.model.TapaDura;
import org.duocexam.thereaderexam.model.Venta;
import org.duocexam.thereaderexam.dao.LibroDao;
import org.duocexam.thereaderexam.dao.ClienteDao;
import org.duocexam.thereaderexam.dao.MySQLLibroDAO;
import org.duocexam.thereaderexam.dao.MySQLClienteDAO;
import org.duocexam.thereaderexam.dao.PersistenciaException;

import java.io.IOException;

public class MainController {

    private static final String VISTA_FORMULARIO_LIBRO = "/org/duocexam/thereaderexam/formulario-libro-view.fxml";
    private static final String VISTA_FORMULARIO_CLIENTE = "/org/duocexam/thereaderexam/formulario-cliente-view.fxml";

    private static final String TODOS_LOS_TIPOS = "Todos";
    private static final String TIPO_TAPA_BLANDA = "Tapa blanda";
    private static final String TIPO_TAPA_DURA = "Tapa dura";
    private static final String TODOS_LOS_ESTADOS = "Todos los estados";

    //Buscador

    @FXML private Label indicadorLabel;
    @FXML private TextField buscarText;
    @FXML private ComboBox<String> filtroTipoBox;
    @FXML private ComboBox<String> filtroEstadoBox;
    @FXML private Button limpiarButton;

    //Información del libro

    @FXML private TextArea infoText;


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


    private final LibroDao libroDao = new MySQLLibroDAO();
    private final ClienteDao clienteDao = new MySQLClienteDAO();

    private final ObservableList<Libro> libros = FXCollections.observableArrayList();
    private FilteredList<Libro> filtrados;

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarFiltros();
        configurarSeleccion();

        infoText.setEditable(false);
        infoText.setWrapText(true);

        // Barra de resumen inferior
        lblResumen.setMaxWidth(Double.MAX_VALUE);
        lblResumen.setStyle("-fx-background-color: #6F4E37; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 6 12 6 12;");

        try {
            libros.setAll(libroDao.obtenerTodos());
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al cargar los libros: " + e.getMessage(), true);
        }
        aplicarFiltros();
        lblMensaje.setText("");
    }

    // Configuración inicial

    private void configurarColumnas() {
        codigoCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        nombreCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombre()));
        autorCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getAutor()));
        editorialCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEditorial()));
        stockCol.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(c.getValue().getStock()));
        estadoCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEstado()));
        clienteCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCliente()));
        precioCol.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(c.getValue().calcularCostoVenta()));

        // Cliente: mostrar el nombre (o un guion si no hay)
        clienteCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Cliente cliente, boolean empty) {
                super.updateItem(cliente, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(cliente == null ? "-" : cliente.getNombreCompleto());
                }
            }
        });

        // Estado con color según el valor
        estadoCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(EstadoLibro estado, boolean empty) {
                super.updateItem(estado, empty);
                if (empty || estado == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(estado.name());
                setStyle(switch (estado) {
                    case DISPONIBLE -> "-fx-background-color: #C8E6C9; -fx-text-fill: #1B5E20; "
                            + "-fx-font-weight: bold; -fx-alignment: CENTER;";
                    case VENDIDO -> "-fx-background-color: #FFE0B2; -fx-text-fill: #E65100; "
                            + "-fx-font-weight: bold; -fx-alignment: CENTER;";
                    case AGOTADO -> "-fx-background-color: #FFCDD2; -fx-text-fill: #B71C1C; "
                            + "-fx-font-weight: bold; -fx-alignment: CENTER;";
                });
            }
        });

        // Precio en formato $12.000
        precioCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number precio, boolean empty) {
                super.updateItem(precio, empty);
                if (empty || precio == null) {
                    setText(null);
                } else {
                    setText(formatoPesos(precio.longValue()));
                }
            }
        });

        filtrados = new FilteredList<>(libros, l -> true);
        SortedList<Libro> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tblLibros.comparatorProperty());
        tblLibros.setItems(ordenados);
    }

    private void configurarFiltros() {
        filtroTipoBox.getItems().setAll(TODOS_LOS_TIPOS, TIPO_TAPA_BLANDA, TIPO_TAPA_DURA);
        filtroTipoBox.setValue(TODOS_LOS_TIPOS);

        filtroEstadoBox.getItems().add(TODOS_LOS_ESTADOS);
        for (EstadoLibro estado : EstadoLibro.values()) {
            filtroEstadoBox.getItems().add(estado.name());
        }
        filtroEstadoBox.setValue(TODOS_LOS_ESTADOS);

        buscarText.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        filtroTipoBox.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        filtroEstadoBox.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    private void configurarSeleccion() {
        BooleanBinding sinSeleccion = tblLibros.getSelectionModel().selectedItemProperty().isNull();

        venderButton.disableProperty().bind(sinSeleccion);
        eliminarButton.disableProperty().bind(sinSeleccion);
        editarButton.disableProperty().bind(sinSeleccion);
        unidadesSpinner.disableProperty().bind(sinSeleccion);

        configurarSpinner(null);

        tblLibros.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> {
            mostrarDetalle(nuevo);
            configurarSpinner(nuevo);
        });
    }

    // Acciones de los botones

    @FXML
    private void onNuevoLibro() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_FORMULARIO_LIBRO));
            Parent raiz = loader.load();
            mostrarModal(raiz, "Nuevo libro");

            Libro nuevo = loader.<FormularioLibroController>getController().getLibroCreado();
            if (nuevo == null) {
                return; // canceló
            }

            boolean existe = libros.stream()
                    .anyMatch(l -> l.getCodigo().equalsIgnoreCase(nuevo.getCodigo()));
            if (existe) {
                mostrarMensaje("Ya existe un libro con el código " + nuevo.getCodigo() + ".", true);
                return;
            }

            libroDao.insertar(nuevo);
            libros.add(nuevo);

            aplicarFiltros();
            tblLibros.getSelectionModel().select(nuevo);
            mostrarMensaje("Libro " + nuevo.getCodigo() + " agregado.", false);

        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensaje("No se pudo abrir el formulario de libro (" + causaRaiz(e) + ").", true);

        } catch (PersistenciaException e) {
            mostrarMensaje("Error al guardar el libro: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onEditar() {
        Libro libro = tblLibros.getSelectionModel().getSelectedItem();
        if (libro == null) {
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_FORMULARIO_LIBRO));
            Parent raiz = loader.load();

            FormularioLibroController formulario = loader.getController();
            formulario.setLibroAEditar(libro);   // el formulario entra en modo edición

            mostrarModal(raiz, "Editar libro");

            if (formulario.getLibroCreado() != null) {   // null = canceló
                libroDao.actualizar(libro);
                refrescarVista();
                mostrarMensaje("Libro " + libro.getCodigo() + " actualizado.", false);
            }

        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensaje("No se pudo abrir el formulario de libro (" + causaRaiz(e) + ").", true);
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al actualizar el libro: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onVender() {
        Libro libro = tblLibros.getSelectionModel().getSelectedItem();
        if (libro == null) {
            return;
        }

        try {
            int stockActual = libro.getStock();
            int unidades = unidadesSpinner.getValue();

            if (stockActual <= 0) {
                throw new IllegalStateException("El libro está agotado y no se puede vender.");
            }
            if (unidades <= 0) {
                throw new IllegalArgumentException("La cantidad a vender debe ser mayor que 0.");
            }
            if (unidades > stockActual) {
                throw new IllegalStateException("No hay suficiente stock disponible (stock actual: " + stockActual + ").");
            }

            Cliente cliente = pedirCliente();
            if (cliente == null) {
                return; // canceló el registro del cliente
            }

            Venta venta = new Venta(libro, cliente, unidades);

            if (clienteDao.existe(cliente.getRut())) {
                clienteDao.actualizar(cliente);
            } else {
                clienteDao.insertar(cliente);
            }

            venta.confirmar();
            libroDao.actualizar(libro);

            refrescarVista();
            mostrarMensaje(venta.obtenerResumen(), false);

        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensaje("No se pudo abrir el formulario de cliente (" + causaRaiz(e) + ").", true);
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarMensaje(e.getMessage(), true);
        } catch (PersistenciaException e) {
            refrescarVista();
            String detalle = (e.getCause() != null && e.getCause().getMessage() != null)
                    ? e.getCause().getMessage()
                    : e.getMessage();
            mostrarMensaje("Error al registrar la venta: " + detalle, true);
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Libro libro = tblLibros.getSelectionModel().getSelectedItem();

        if (libro == null) {
            mostrarMensaje("Selecciona un libro primero.", true);
            return;
        }

        try {
            libro.avanzarEstado();
            libroDao.actualizar(libro);

            refrescarVista();
            mostrarMensaje("Estado actualizado a " + libro.getEstado() + ".", false);

        } catch (PersistenciaException e) {
            mostrarMensaje("Error al actualizar el estado: " + e.getMessage(), true);
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onEliminar() {
        Libro libro = tblLibros.getSelectionModel().getSelectedItem();

        if (libro == null) {
            mostrarMensaje("Selecciona un libro primero.", true);
            return;
        }

        Alert alerta = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Eliminar el libro " + libro.getCodigo() + " - " + libro.getNombre() + "?",
                ButtonType.YES,
                ButtonType.NO
        );

        alerta.setHeaderText(null);
        alerta.setTitle("Eliminar libro");

        if (alerta.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                libroDao.eliminar(libro.getCodigo());

                libros.remove(libro);
                aplicarFiltros();

                mostrarMensaje("Libro " + libro.getCodigo() + " eliminado.", false);

            } catch (PersistenciaException e) {
                mostrarMensaje("Error al eliminar el libro: " + e.getMessage(), true);
            }
        }
    }



    @FXML
    private void onLimpiar() {
        buscarText.clear();
        filtroTipoBox.setValue(TODOS_LOS_TIPOS);
        filtroEstadoBox.setValue(TODOS_LOS_ESTADOS);
        tblLibros.getSelectionModel().clearSelection();
        lblMensaje.setText("");
    }

    // Filtros

    private void aplicarFiltros() {
        filtrados.setPredicate(this::coincideConFiltros);
        actualizarResumen();
    }

    private boolean coincideConFiltros(Libro libro) {
        String texto = buscarText.getText() == null ? "" : buscarText.getText().strip().toLowerCase();

        boolean coincideTexto = texto.isEmpty()
                || libro.getCodigo().toLowerCase().contains(texto)
                || libro.getNombre().toLowerCase().contains(texto)
                || libro.getAutor().toLowerCase().contains(texto)
                || libro.getEditorial().toLowerCase().contains(texto);

        String tipo = filtroTipoBox.getValue();
        boolean coincideTipo = tipo == null
                || TODOS_LOS_TIPOS.equals(tipo)
                || (TIPO_TAPA_BLANDA.equals(tipo) && libro instanceof TapaBlanda)
                || (TIPO_TAPA_DURA.equals(tipo) && libro instanceof TapaDura);

        String estado = filtroEstadoBox.getValue();
        boolean coincideEstado = estado == null
                || TODOS_LOS_ESTADOS.equals(estado)
                || libro.getEstado().name().equals(estado);

        return coincideTexto && coincideTipo && coincideEstado;
    }



    // Se usa después de modificar un libro (los objetos del modelo no son observables)
    private void refrescarVista() {
        tblLibros.refresh();
        aplicarFiltros();
        Libro seleccionado = tblLibros.getSelectionModel().getSelectedItem();
        mostrarDetalle(seleccionado);
        configurarSpinner(seleccionado);
    }

    private void mostrarDetalle(Libro libro) {
        infoText.setText(libro == null ? "" : libro.obtenerDetalle().replace(" | ", "\n"));
    }

    private void configurarSpinner(Libro libro) {
        int maximo = libro == null ? 1 : Math.max(1, libro.getStock());
        unidadesSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, maximo, 1));
    }

    private void actualizarResumen() {
        long disponibles = libros.stream().filter(l -> l.getEstado() == EstadoLibro.DISPONIBLE).count();
        long vendidos = libros.stream().filter(l -> l.getEstado() == EstadoLibro.VENDIDO).count();
        long agotados = libros.stream().filter(l -> l.getEstado() == EstadoLibro.AGOTADO).count();

        // Inventario valorizado = precio de venta de cada libro x unidades que quedan en stock
        long inventario = libros.stream()
                .mapToLong(l -> (long) l.calcularCostoVenta() * l.getStock())
                .sum();

        indicadorLabel.setText("Mostrando " + filtrados.size() + " de " + libros.size() + " libros");
        lblResumen.setText("Libros: " + libros.size()
                + "  ·  Disponibles: " + disponibles
                + "  ·  Vendidos: " + vendidos
                + "  ·  Agotados: " + agotados
                + "  |  Inventario valorizado: " + formatoPesos(inventario));
    }

    // Mostrar los fallos desde raiz
    private static String causaRaiz(Throwable error) {
        Throwable causa = error;
        while (causa.getCause() != null) {
            causa = causa.getCause();
        }
        String detalle = causa.getMessage() == null ? "" : ": " + causa.getMessage();
        return causa.getClass().getSimpleName() + detalle;
    }

    private static String formatoPesos(long monto) {
        return "$" + String.format("%,d", monto).replace(',', '.');
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.setStyle(esError ? "-fx-text-fill: #B00020;" : "-fx-text-fill: #2E7D32;");
    }



    private Cliente pedirCliente() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_FORMULARIO_CLIENTE));
        Parent raiz = loader.load();
        mostrarModal(raiz, "Registro cliente");
        return loader.<FormularioClienteController>getController().getClienteCreado();
    }

    private void mostrarModal(Parent raiz, String titulo) {
        Stage ventana = new Stage();
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.initOwner(tblLibros.getScene().getWindow());
        ventana.setTitle(titulo);
        ventana.setScene(new Scene(raiz));
        ventana.setResizable(false);
        ventana.showAndWait();
    }

    // Datos de ejemplo para probar la interfaz sin base de datos por que un nos falta el dao juajua

    private void cargarDatosDePrueba() {
        libros.add(new TapaBlanda("LIB001", "Cien Años De Soledad", "Gabriel Garcia Marquez",
                "Sudamericana", 25, EstadoLibro.DISPONIBLE, "BOLSILLO", "MATE"));
        libros.add(new TapaDura("LIB002", "Don Quijote De La Mancha", "Miguel De Cervantes",
                "Planeta", 10, EstadoLibro.DISPONIBLE, "CLASICO", "SI"));
        libros.add(new TapaDura("LIB003", "El Principito", "Antoine De Saint Exupery",
                "Salamandra", 0, EstadoLibro.AGOTADO, "EDICION ESPECIAL", "NO"));
    }
}






