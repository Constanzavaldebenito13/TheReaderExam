package org.duocexam.thereaderexam.controller;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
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

import org.duocexam.thereaderexam.dao.PersistenciaException;
import org.duocexam.thereaderexam.model.Cliente;
import org.duocexam.thereaderexam.model.EstadoLibro;
import org.duocexam.thereaderexam.model.Libro;
import org.duocexam.thereaderexam.model.TapaBlanda;
import org.duocexam.thereaderexam.model.TapaDura;
import org.duocexam.thereaderexam.model.Venta;
import org.duocexam.thereaderexam.repository.LibreriaRepository;

import java.io.IOException;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;

public class MainController {

    private static final String VISTA_FORMULARIO_LIBRO =
            "/org/duocexam/thereaderexam/formulario-libro-view.fxml";

    private static final String VISTA_FORMULARIO_CLIENTE =
            "/org/duocexam/thereaderexam/formulario-cliente-view.fxml";

    private static final String TODOS_LOS_TIPOS = "Todos";
    private static final String TIPO_TAPA_BLANDA = "Tapa blanda";
    private static final String TIPO_TAPA_DURA = "Tapa dura";
    private static final String TODOS_LOS_ESTADOS = "Todos los estados";

    @FXML
    private Label indicadorLabel;
    @FXML
    private TextField buscarText;
    @FXML
    private ComboBox<String> filtroTipoBox;
    @FXML
    private ComboBox<String> filtroEstadoBox;
    @FXML
    private Button limpiarButton;

    @FXML
    private TextArea infoText;

    @FXML
    private Label unidadesLabel;
    @FXML
    private Spinner<Integer> unidadesSpinner;
    @FXML
    private Button venderButton;

    @FXML
    private TableView<Libro> tblLibros;

    @FXML
    private TableColumn<Libro, String> codigoCol;
    @FXML
    private TableColumn<Libro, String> nombreCol;
    @FXML
    private TableColumn<Libro, String> autorCol;
    @FXML
    private TableColumn<Libro, String> editorialCol;
    @FXML
    private TableColumn<Libro, Number> stockCol;
    @FXML
    private TableColumn<Libro, EstadoLibro> estadoCol;
    @FXML
    private TableColumn<Libro, Cliente> clienteCol;
    @FXML
    private TableColumn<Libro, Number> precioCol;

    @FXML
    private Button nuevoLibroButton;
    @FXML
    private Button editarButton;
    @FXML
    private Button eliminarButton;

    @FXML
    private Label lblMensaje;
    @FXML
    private Label lblResumen;

    private final LibreriaRepository repository;

    private final ObservableList<Libro> libros =
            FXCollections.observableArrayList();

    private final BooleanProperty datosCargados =
            new SimpleBooleanProperty(false);

    private FilteredList<Libro> filtrados;

    public MainController(LibreriaRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @FXML
    private void initialize() {

        configurarColumnas();
        configurarFiltros();
        configurarSeleccion();

        infoText.setEditable(false);
        infoText.setWrapText(true);

        lblMensaje.setWrapText(true);
        lblMensaje.setMaxWidth(Double.MAX_VALUE);

        lblResumen.setMaxWidth(Double.MAX_VALUE);

        lblResumen.setStyle(
                "-fx-background-color: #6F4E37;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-padding: 6 12 6 12;");

        limpiarButton.setTooltip(
                new Tooltip("Limpiar filtros y recargar desde MySQL"));

        try {

            recargarLibros(null);

            mostrarMensaje("", false);

        } catch (PersistenciaException e) {

            mostrarMensaje(
                    e.getMessage() + " Pulse Limpiar para reintentar.",
                    true);
        }
    }

    private void configurarColumnas() {

        codigoCol.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getCodigo()));

        nombreCol.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getNombre()));

        autorCol.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getAutor()));

        editorialCol.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getEditorial()));

        stockCol.setCellValueFactory(c ->
                new ReadOnlyIntegerWrapper(c.getValue().getStock()));

        estadoCol.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getEstado()));

        clienteCol.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getCliente()));

        precioCol.setCellValueFactory(c ->
                new ReadOnlyIntegerWrapper(
                        c.getValue().calcularCostoVenta()));

        clienteCol.setCellFactory(col -> new TableCell<>() {

            @Override
            protected void updateItem(Cliente cliente, boolean empty) {

                super.updateItem(cliente, empty);

                setText(empty ? null
                        : cliente == null
                        ? "-"
                        : cliente.getNombreCompleto());
            }
        });

        precioCol.setCellFactory(col -> new TableCell<>() {

            @Override
            protected void updateItem(Number precio, boolean empty) {

                super.updateItem(precio, empty);

                setText(empty || precio == null
                        ? null
                        : formatoPesos(precio.longValue()));
            }
        });

        // Variante I2: diferenciación de filas completas.

        tblLibros.setRowFactory(tabla -> new TableRow<>() {

            {
                selectedProperty().addListener(
                        (obs, anterior, nuevo) -> actualizarEstilo());
            }

            @Override
            protected void updateItem(Libro libro, boolean empty) {

                super.updateItem(libro, empty);

                actualizarEstilo();
            }

            private void actualizarEstilo() {

                Libro libro = getItem();

                if (isEmpty() || libro == null) {

                    setStyle("");
                    return;
                }

                String color = switch (libro.getEstado()) {

                    case DISPONIBLE -> "#C8E6C9";
                    case VENDIDO -> "#FFE0B2";
                    case AGOTADO -> "#FFCDD2";
                };

                String borde = isSelected()
                        ? "#6F4E37"
                        : "transparent";

                setStyle(
                        "-fx-background-color: " + color + ";"
                                + "-fx-border-color: " + borde + ";"
                                + "-fx-border-width: 2;"
                                + "-fx-text-background-color: #202020;"
                                + "-fx-text-fill: #202020;");
            }
        });

        filtrados = new FilteredList<>(libros, libro -> true);

        SortedList<Libro> ordenados = new SortedList<>(filtrados);

        ordenados.comparatorProperty().bind(
                tblLibros.comparatorProperty());

        tblLibros.setItems(ordenados);
    }

    private void configurarFiltros() {

        filtroTipoBox.getItems().setAll(
                TODOS_LOS_TIPOS,
                TIPO_TAPA_BLANDA,
                TIPO_TAPA_DURA);

        filtroTipoBox.setValue(TODOS_LOS_TIPOS);

        filtroEstadoBox.getItems().setAll(TODOS_LOS_ESTADOS);

        for (EstadoLibro estado : EstadoLibro.values()) {

            filtroEstadoBox.getItems().add(estado.name());
        }

        filtroEstadoBox.setValue(TODOS_LOS_ESTADOS);

        buscarText.textProperty().addListener(
                (obs, anterior, nuevo) -> aplicarFiltros());

        filtroTipoBox.valueProperty().addListener(
                (obs, anterior, nuevo) -> aplicarFiltros());

        filtroEstadoBox.valueProperty().addListener(
                (obs, anterior, nuevo) -> aplicarFiltros());
    }

    private void configurarSeleccion() {

        BooleanBinding sinSeleccion = tblLibros
                .getSelectionModel()
                .selectedItemProperty()
                .isNull();

        BooleanBinding sinStock = Bindings.createBooleanBinding(
                () -> {

                    Libro libro = tblLibros
                            .getSelectionModel().getSelectedItem();

                    return libro == null || libro.getStock() <= 0
                            || libro.getEstado() == EstadoLibro.AGOTADO;
                },
                tblLibros.getSelectionModel().selectedItemProperty()
        );

        nuevoLibroButton.disableProperty().bind(
                datosCargados.not());

        editarButton.disableProperty().bind(
                sinSeleccion.or(datosCargados.not()));

        eliminarButton.disableProperty().bind(
                sinSeleccion.or(datosCargados.not()));

        venderButton.disableProperty().bind(
                sinStock.or(datosCargados.not()));

        unidadesSpinner.disableProperty().bind(
                sinStock.or(datosCargados.not()));

        unidadesSpinner.setEditable(false);

        configurarSpinner(null);

        tblLibros.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, nuevo) -> {

                    mostrarDetalle(nuevo);
                    configurarSpinner(nuevo);
                });
    }

    @FXML
    private void onNuevoLibro() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(VISTA_FORMULARIO_LIBRO));

            Parent raiz = loader.load();

            mostrarModal(raiz, "Nuevo libro");

            Libro nuevo = loader
                    .<FormularioLibroController>getController()
                    .getLibroCreado();

            if (nuevo == null) {
                return;
            }

            ejecutarOperacion(() -> {

                repository.agregarLibro(nuevo);

                return "Libro " + nuevo.getCodigo() + " agregado.";

            }, nuevo.getCodigo());

        } catch (IOException e) {

            mostrarMensaje(
                    "No se pudo abrir el formulario de libro.", true);
        }
    }

    @FXML
    private void onEditar() {

        Libro original = tblLibros
                .getSelectionModel().getSelectedItem();

        if (original == null) {
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(VISTA_FORMULARIO_LIBRO));

            Parent raiz = loader.load();

            FormularioLibroController formulario =
                    loader.getController();

            formulario.setLibroAEditar(original);

            mostrarModal(raiz, "Editar libro");

            Libro cambios = formulario.getLibroCreado();

            if (cambios == null) {
                return;
            }

            ejecutarOperacion(() -> {

                repository.editarLibro(original, cambios);

                return "Libro " + original.getCodigo()
                        + " actualizado.";

            }, original.getCodigo());

        } catch (IOException e) {

            mostrarMensaje(
                    "No se pudo abrir el formulario de edición.", true);
        }
    }

    @FXML
    private void onVender() {

        Libro libro = tblLibros
                .getSelectionModel().getSelectedItem();

        if (libro == null || libro.getStock() <= 0) {
            return;
        }

        int cantidad = unidadesSpinner.getValue();

        try {

            Venta.validarLimite(0, cantidad);

            Cliente cliente = pedirCliente();

            if (cliente == null) {
                return;
            }

            ejecutarOperacion(() -> {

                Venta venta = repository.registrarVenta(
                        libro.getCodigo(), cliente, cantidad);

                return "Venta #" + venta.getId()
                        + " registrada. Unidades: "
                        + venta.getCantidad()
                        + ". Total: "
                        + formatoPesos(venta.calcularTotal());

            }, libro.getCodigo());

        } catch (IOException e) {

            mostrarMensaje(
                    "No se pudo abrir el formulario de cliente.", true);

        } catch (IllegalArgumentException | IllegalStateException e) {

            mostrarMensaje(e.getMessage(), true);
        }
    }

    @FXML
    private void onEliminar() {

        Libro libro = tblLibros
                .getSelectionModel().getSelectedItem();

        if (libro == null) {
            return;
        }

        Alert alerta = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Eliminar el libro " + libro.getCodigo()
                        + " - " + libro.getNombre() + "?",
                ButtonType.YES,
                ButtonType.NO
        );

        alerta.initOwner(tblLibros.getScene().getWindow());
        alerta.setHeaderText(null);
        alerta.setTitle("Eliminar libro");

        if (alerta.showAndWait().orElse(ButtonType.NO)
                != ButtonType.YES) {

            return;
        }

        ejecutarOperacion(() -> {

            repository.eliminarLibro(libro.getCodigo());

            return "Libro " + libro.getCodigo() + " eliminado.";

        }, null);
    }

    @FXML
    private void onLimpiar() {

        buscarText.clear();

        filtroTipoBox.setValue(TODOS_LOS_TIPOS);
        filtroEstadoBox.setValue(TODOS_LOS_ESTADOS);

        try {

            recargarLibros(null);

            mostrarMensaje("", false);

        } catch (PersistenciaException e) {

            mostrarMensaje(e.getMessage(), true);
        }
    }

    private void ejecutarOperacion(
            Supplier<String> operacion, String codigoSeleccionado) {

        String mensaje;

        try {

            mensaje = operacion.get();

        } catch (IllegalArgumentException
                 | IllegalStateException
                 | PersistenciaException e) {

            try {

                recargarLibros(codigoSeleccionado);

                mostrarMensaje(e.getMessage(), true);

            } catch (PersistenciaException errorRecarga) {

                mostrarMensaje(
                        e.getMessage()
                                + " No se pudo recargar el inventario."
                                + " Pulse Limpiar para reintentar.",
                        true);
            }

            return;
        }

        try {

            recargarLibros(codigoSeleccionado);

            mostrarMensaje(mensaje, false);

        } catch (PersistenciaException e) {

            mostrarMensaje(
                    mensaje
                            + " La operación se guardó, pero no se pudo "
                            + "recargar el inventario. Pulse Limpiar.",
                    true);
        }
    }

    private void recargarLibros(String codigoSeleccionado) {

        datosCargados.set(false);

        tblLibros.getSelectionModel().clearSelection();

        try {

            libros.setAll(repository.obtenerLibros());

            aplicarFiltros();

            datosCargados.set(true);

            if (codigoSeleccionado != null) {

                filtrados.stream()
                        .filter(libro -> libro.getCodigo()
                                .equals(codigoSeleccionado))
                        .findFirst()
                        .ifPresent(libro -> tblLibros
                                .getSelectionModel().select(libro));
            }

        } catch (PersistenciaException e) {

            libros.clear();

            aplicarFiltros();

            throw e;
        }
    }

    private void aplicarFiltros() {

        filtrados.setPredicate(this::coincideConFiltros);

        actualizarResumen();
    }

    private boolean coincideConFiltros(Libro libro) {

        String texto = buscarText.getText() == null
                ? ""
                : buscarText.getText()
                .strip().toLowerCase(Locale.ROOT);

        boolean coincideTexto = texto.isEmpty()
                || libro.getCodigo().toLowerCase(Locale.ROOT)
                .contains(texto)
                || libro.getNombre().toLowerCase(Locale.ROOT)
                .contains(texto)
                || libro.getAutor().toLowerCase(Locale.ROOT)
                .contains(texto)
                || libro.getEditorial().toLowerCase(Locale.ROOT)
                .contains(texto);

        String tipo = filtroTipoBox.getValue();

        boolean coincideTipo = tipo == null
                || TODOS_LOS_TIPOS.equals(tipo)
                || (TIPO_TAPA_BLANDA.equals(tipo)
                && libro instanceof TapaBlanda)
                || (TIPO_TAPA_DURA.equals(tipo)
                && libro instanceof TapaDura);

        String estado = filtroEstadoBox.getValue();

        boolean coincideEstado = estado == null
                || TODOS_LOS_ESTADOS.equals(estado)
                || libro.getEstado().name().equals(estado);

        return coincideTexto && coincideTipo && coincideEstado;
    }

    private void mostrarDetalle(Libro libro) {

        infoText.setText(libro == null
                ? ""
                : libro.obtenerDetalle().replace(" | ", "\n"));
    }

    private void configurarSpinner(Libro libro) {

        int stock = libro == null ? 0 : libro.getStock();

        if (stock == 0) {

            unidadesSpinner.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(
                            0, 0, 0));

        } else {

            unidadesSpinner.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(
                            1, stock, 1));
        }
    }

    private void actualizarResumen() {

        long disponibles = libros.stream()
                .filter(l -> l.getEstado() == EstadoLibro.DISPONIBLE)
                .count();

        long vendidos = libros.stream()
                .filter(l -> l.getEstado() == EstadoLibro.VENDIDO)
                .count();

        long agotados = libros.stream()
                .filter(l -> l.getEstado() == EstadoLibro.AGOTADO)
                .count();

        long inventario = repository.calcularValorInventario(libros);

        indicadorLabel.setText(
                "Mostrando " + filtrados.size()
                        + " de " + libros.size() + " libros");

        lblResumen.setText(
                "Libros: " + libros.size()
                        + "  ·  Disponibles: " + disponibles
                        + "  ·  Vendidos: " + vendidos
                        + "  ·  Agotados: " + agotados
                        + "  |  Inventario valorizado: "
                        + formatoPesos(inventario));
    }

    private static String formatoPesos(long monto) {

        return "$" + String.format(Locale.US, "%,d", monto)
                .replace(',', '.');
    }

    private void mostrarMensaje(String texto, boolean esError) {

        lblMensaje.setText(texto);

        lblMensaje.setStyle(esError
                ? "-fx-text-fill: #B00020;"
                : "-fx-text-fill: #2E7D32;");
    }

    private Cliente pedirCliente() throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(VISTA_FORMULARIO_CLIENTE));

        Parent raiz = loader.load();

        mostrarModal(raiz, "Registro cliente");

        return loader.<FormularioClienteController>getController()
                .getClienteCreado();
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
}
