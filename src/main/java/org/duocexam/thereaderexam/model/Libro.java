package org.duocexam.thereaderexam.model;

public abstract class Libro implements GestionableLibro {

    // Constantes del negocio

    private static final int STOCK_MAXIMO = 10000;

    // Atributos comunes

    private final String codigo;
    private String nombre;
    private String autor;
    private String editorial;
    private int stock;
    private EstadoLibro estado;
    private Cliente cliente;

    // Constructores

    protected Libro(String codigo, String nombre, String autor,
                    String editorial, int stock,
                    EstadoLibro estado) {

        this(codigo, nombre, autor, editorial,
                stock, estado, null);
    }

    protected Libro(String codigo, String nombre, String autor,
                    String editorial, int stock,
                    EstadoLibro estado, Cliente cliente) {

        this.codigo = validarCodigo(codigo);
        this.nombre = validarTexto(nombre, "El nombre");
        this.autor = validarTexto(autor, "El autor");
        this.editorial = validarTexto(editorial, "La editorial");

        validarStock(stock);
        validarCoherencia(stock, estado, cliente);

        this.stock = stock;
        this.estado = estado;
        this.cliente = cliente;
    }

    // Getters y setters

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = validarTexto(nombre, "El nombre");
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = validarTexto(autor, "El autor");
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = validarTexto(editorial, "La editorial");
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {

        validarStock(stock);

        EstadoLibro nuevoEstado = estado;

        if (stock == 0 && estado == EstadoLibro.DISPONIBLE) {
            nuevoEstado = EstadoLibro.AGOTADO;

        } else if (stock > 0 && estado == EstadoLibro.AGOTADO) {
            nuevoEstado = EstadoLibro.DISPONIBLE;
        }

        validarCoherencia(stock, nuevoEstado, cliente);

        this.stock = stock;
        this.estado = nuevoEstado;
    }

    public EstadoLibro getEstado() {
        return estado;
    }

    public void setEstado(EstadoLibro estado) {

        validarEstado(estado);

        if (this.estado == estado) {
            return;
        }

        if (estado != obtenerSiguienteEstado()) {

            throw new IllegalStateException(
                    "No se permite cambiar el estado de "
                            + this.estado + " a " + estado + ".");
        }

        validarCoherencia(stock, estado, cliente);

        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {

        validarCoherencia(stock, estado, cliente);

        this.cliente = cliente;
    }

    // Validaciones internas

    private static String validarCodigo(String codigo) {

        if (codigo == null
                || !codigo.matches("[A-Z]{3}[0-9]{3}")) {

            throw new IllegalArgumentException(
                    "El código debe tener 3 letras mayúsculas "
                            + "y 3 dígitos (ej: TRD101).");
        }

        return codigo;
    }

    private static String validarTexto(String texto,
                                       String campo) {

        if (texto == null || texto.isBlank()) {

            throw new IllegalArgumentException(
                    campo + " no puede estar vacío.");
        }

        return texto.strip();
    }

    private static void validarStock(int stock) {

        if (stock < 0 || stock > STOCK_MAXIMO) {

            throw new IllegalArgumentException(
                    "El stock debe estar entre 0 y "
                            + STOCK_MAXIMO + " unidades.");
        }
    }

    private static void validarEstado(EstadoLibro estado) {

        if (estado == null) {

            throw new IllegalArgumentException(
                    "El estado del libro no puede ser nulo.");
        }
    }

    private static void validarCoherencia(int stock,
                                          EstadoLibro estado,
                                          Cliente cliente) {

        validarEstado(estado);

        if (stock == 0
                && estado == EstadoLibro.DISPONIBLE) {

            throw new IllegalArgumentException(
                    "Un libro sin stock no puede estar DISPONIBLE.");
        }

        if (stock > 0
                && estado == EstadoLibro.AGOTADO) {

            throw new IllegalArgumentException(
                    "Un libro con stock no puede estar AGOTADO.");
        }

        if (estado == EstadoLibro.VENDIDO
                && cliente == null) {

            throw new IllegalStateException(
                    "Un libro en estado VENDIDO "
                            + "debe tener un cliente asignado.");
        }
    }

    // Operaciones de inventario

    @Override
    public void agregarStock(int cantidad) {

        if (cantidad <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad a agregar debe ser positiva.");
        }

        if (cantidad > STOCK_MAXIMO - stock) {

            throw new IllegalArgumentException(
                    "La cantidad ingresada supera "
                            + "el límite general de stock.");
        }

        setStock(stock + cantidad);
    }

    // Sobrecarga

    public void descontarStock() {
        descontarStock(1);
    }

    @Override
    public void descontarStock(int cantidad) {

        if (cantidad <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad a descontar debe ser positiva.");
        }

        if (cantidad > stock) {

            throw new IllegalStateException(
                    "Stock insuficiente. Unidades disponibles: "
                            + stock + ".");
        }

        setStock(stock - cantidad);
    }

    // Gestión de estados

    private EstadoLibro obtenerSiguienteEstado() {

        return switch (estado) {

            case DISPONIBLE -> EstadoLibro.VENDIDO;

            case VENDIDO -> EstadoLibro.AGOTADO;

            case AGOTADO -> throw new IllegalStateException(
                    "El libro ya se encuentra en el último estado.");
        };
    }

    @Override
    public void avanzarEstado() {
        setEstado(obtenerSiguienteEstado());
    }

    // Comportamientos especializados por las clases hijas

    @Override
    public abstract String obtenerDetalle();

    public abstract int calcularCostoVenta();
}
