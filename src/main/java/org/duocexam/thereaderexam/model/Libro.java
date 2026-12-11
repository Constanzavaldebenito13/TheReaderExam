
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

    // Constructor en caso que se haya registrado el libro

    protected Libro(String codigo, String nombre, String autor,
                    String editorial, int stock, EstadoLibro estado) {
        this(codigo, nombre, autor, editorial, stock, estado, null);
    }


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

        validarCoherenciaStockEstado();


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

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
        if (this.cliente != null && this.estado == EstadoLibro.DISPONIBLE) {
            setEstado(EstadoLibro.VENDIDO);
        }

    }

    public EstadoLibro getEstado() {
        return estado;
    }

    public void setEstado(EstadoLibro estado) {
        validarEstado(estado);
        if (this.estado == estado) {
            return;
        }

        if (estado == EstadoLibro.VENDIDO && this.cliente == null) {
            throw new IllegalStateException(
                    "Un libro en estado VENDIDO debe tener un cliente asignado.");
        }

        if (estado == EstadoLibro.AGOTADO && this.stock > 0) {
            throw new IllegalStateException(
                    "Un libro con stock no puede estar AGOTADO.");
        }

        if (estado == EstadoLibro.DISPONIBLE && this.stock == 0) {
            throw new IllegalStateException(
                    "Un libro sin stock no puede estar DISPONIBLE.");
        }

        boolean esReposicionDesdeAgotado =
                this.estado == EstadoLibro.AGOTADO
                        && estado == EstadoLibro.DISPONIBLE
                        && this.stock > 0;

        boolean esAgotamientoValido =
                estado == EstadoLibro.AGOTADO
                        && this.stock == 0
                        && (this.estado == EstadoLibro.DISPONIBLE || this.estado == EstadoLibro.VENDIDO);

        boolean esVentaDesdeDisponible =
                this.estado == EstadoLibro.DISPONIBLE
                        && estado == EstadoLibro.VENDIDO
                        && this.cliente != null;

        if (!esReposicionDesdeAgotado && !esAgotamientoValido && !esVentaDesdeDisponible) {
            throw new IllegalStateException(
                    "No se permite cambiar el estado de "
                            + this.estado + " a " + estado + ".");
        }

        this.estado = estado;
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

    private void validarCoherenciaStockEstado() {


        if (this.stock == 0 && this.estado == EstadoLibro.DISPONIBLE) {
            throw new IllegalArgumentException(
                    "Un libro sin stock no puede estar DISPONIBLE.");
        }

        if (this.stock > 0 && this.estado == EstadoLibro.AGOTADO) {
            throw new IllegalArgumentException(
                    "Un libro con stock no puede estar AGOTADO.");
        }

        if (this.estado == EstadoLibro.VENDIDO && this.cliente == null) {
            throw new IllegalStateException(
                    "Un libro en estado VENDIDO debe tener un cliente asignado.");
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

        if (this.stock > 0 && this.estado == EstadoLibro.AGOTADO) {
            setEstado(EstadoLibro.DISPONIBLE);
        }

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

        if (this.stock == 0) {
            setEstado(EstadoLibro.AGOTADO);
        }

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
        setEstado(obtenerSiguienteEstado());
    }

    // Comportamientos especializados por las clases hijas

    public abstract String obtenerDetalle();

    public abstract int calcularCostoVenta();
}
