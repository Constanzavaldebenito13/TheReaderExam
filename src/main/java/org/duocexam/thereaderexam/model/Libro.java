
package org.duocexam.thereaderexam.model;

public abstract class Libro {

    private static final int STOCK_MAXIMO = 10000;

    private final String codigo;
    private String nombre;
    private String autor;
    private String editorial;
    private int stock;
    private EstadoLibro estado;
    private Cliente cliente;

    // Constructor

    protected Libro(String codigo, String nombre, String autor,
                    String editorial, int stock,
                    EstadoLibro estado, Cliente cliente) {

        if (codigo == null || !codigo.matches("[A-Z]{3}[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "El código debe tener 3 letras mayúsculas "
                            + "y 3 dígitos (ej: TRD101).");
        }

        this.codigo = codigo;

        setNombre(nombre);
        setAutor(autor);
        setEditorial(editorial);

        validarStock(stock);
        this.stock = stock;

        validarEstado(estado);
        this.estado = estado;

        setCliente(cliente);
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

        if (editorial == null || editorial.isBlank()) {
            throw new IllegalArgumentException(
                    "La editorial no puede estar vacía.");
        }

        this.editorial = editorial.strip();
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        validarStock(stock);
        this.stock = stock;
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

        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }

        this.cliente = cliente;
    }

    // Validaciones internas

    private static String validarTexto(String texto, String campo) {

        if (texto == null || texto.isBlank()
                || !texto.strip().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {

            throw new IllegalArgumentException(
                    campo + " no puede estar vacío "
                            + "y solo debe contener letras.");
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

    // Operaciones de inventario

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

    public void descontarStock() {
        descontarStock(1);
    }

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

    public void avanzarEstado() {
        this.estado = obtenerSiguienteEstado();
    }

    // Comportamientos especializados por las clases hijas

    public abstract String obtenerDetalle();

    public abstract int calcularCostoVenta();
}
