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

    protected Libro(String codigo, String nombre, String autor,
                    String editorial, int stock, EstadoLibro estado) {
        this(codigo, nombre, autor, editorial, stock, estado, null);
    }

    protected Libro(String codigo, String nombre, String autor,
                    String editorial, int stock, EstadoLibro estado, Cliente cliente) {
        if (codigo == null || !codigo.matches("^[A-Z]{3}\\d{3}$")) {
            throw new IllegalArgumentException(
                    "El código debe tener 3 letras mayúsculas y 3 dígitos (ej: TRD101).");
        }
        this.codigo = codigo;

        setNombre(nombre);
        setAutor(autor);
        setEditorial(editorial);
        setStock(stock);
        setEstado(estado);
        setCliente(cliente);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()
                || !nombre.strip().matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")) {
            throw new IllegalArgumentException(
                    "El nombre no puede estar vacío y solo debe contener letras.");
        }
        this.nombre = nombre.strip();
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.isBlank()
                || !autor.strip().matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")) {
            throw new IllegalArgumentException(
                    "El autor no puede estar vacío y solo debe contener letras.");
        }
        this.autor = autor.strip();
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        if (editorial == null || editorial.isBlank()) {
            throw new IllegalArgumentException("La editorial no puede estar vacía.");
        }
        this.editorial = editorial.strip();
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0 || stock > STOCK_MAXIMO) {
            throw new IllegalArgumentException(
                    "El stock debe estar entre 0 y " + STOCK_MAXIMO + ".");
        }
        this.stock = stock;
    }

    public EstadoLibro getEstado() {
        return estado;
    }

    public void setEstado(EstadoLibro estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    // Comportamiento común (C3)
    public void agregarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a agregar debe ser positiva.");
        }
        setStock(this.stock + cantidad);

        if (this.estado==EstadoLibro.AGOTADO && this.stock>0){
            this.estado = EstadoLibro.DISPONIBLE;
        }
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser positiva.");
        }
        if (cantidad > this.stock) {
            throw new IllegalStateException("Stock insuficiente.");
        }
        setStock(this.stock - cantidad);

        if (this.stock == 0) {
            this.estado = EstadoLibro.AGOTADO;
        }
    }

    // Avanza según el orden C6: DISPONIBLE -> VENDIDO -> AGOTADO
    public void avanzarEstado() {
        switch (this.estado) {
            case DISPONIBLE -> this.estado = EstadoLibro.VENDIDO;
            case VENDIDO -> this.estado = EstadoLibro.AGOTADO;
            case AGOTADO -> throw new IllegalStateException("El libro ya está en el último estado (AGOTADO).");
        }
    }

    public abstract String obtenerDetalle();

    public abstract int calcularCostoVenta();
}


