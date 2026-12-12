package org.duocexam.thereaderexam.model;

import java.text.Normalizer;

public abstract class Libro implements GestionableLibro {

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
                    String editorial, int stock, EstadoLibro estado,
                    Cliente cliente) {

        this.codigo = validarCodigo(codigo);
        this.nombre = validarTexto(nombre, "El nombre", 200, true);
        this.autor = validarTexto(autor, "El autor", 150, false);
        this.editorial = validarTexto(editorial, "La editorial", 150, false);

        validarStock(stock);
        validarCoherencia(stock, estado, cliente);

        this.stock = stock;
        this.estado = estado;
        this.cliente = cliente == null ? null : cliente.copiar();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = validarTexto(nombre, "El nombre", 200, true);
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = validarTexto(autor, "El autor", 150, false);
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = validarTexto(
                editorial, "La editorial", 150, false);
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {

        validarStock(stock);

        EstadoLibro nuevoEstado = estado;
        Cliente nuevoCliente = cliente;

        if (stock == 0) {
            nuevoEstado = EstadoLibro.AGOTADO;

        } else if (estado == EstadoLibro.AGOTADO) {
            nuevoEstado = EstadoLibro.DISPONIBLE;
            nuevoCliente = null;
        }

        validarCoherencia(stock, nuevoEstado, nuevoCliente);

        this.stock = stock;
        this.estado = nuevoEstado;
        this.cliente = nuevoCliente;
    }

    public EstadoLibro getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente == null ? null : cliente.copiar();
    }

    private static String validarCodigo(String codigo) {

        if (codigo == null || !codigo.matches("[A-Z]{3}[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "El código debe tener 3 letras mayúsculas "
                            + "y 3 dígitos (ej: TRD101).");
        }

        return codigo;
    }

    private static String validarTexto(String texto, String campo,
                                       int maximo, boolean esTitulo) {

        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(
                    campo + " no puede estar vacío.");
        }

        String normalizado = Normalizer.normalize(
                texto.strip(), Normalizer.Form.NFC);

        if (normalizado.codePointCount(0, normalizado.length()) > maximo) {
            throw new IllegalArgumentException(
                    campo + " no puede superar los "
                            + maximo + " caracteres.");
        }

        if (normalizado.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException(
                    campo + " contiene caracteres de control no válidos.");
        }

        if (esTitulo) {

            if (!normalizado.codePoints()
                    .anyMatch(Character::isLetterOrDigit)) {

                throw new IllegalArgumentException(
                        campo + " debe contener letras o números.");
            }

        } else {

            if (!normalizado.codePoints().anyMatch(Character::isLetter)
                    || !normalizado.matches(
                    "[\\p{L}\\p{M}\\p{N} .,'’\\-&()/]+")) {

                throw new IllegalArgumentException(
                        campo + " contiene caracteres no válidos.");
            }
        }

        return normalizado;
    }

    private static void validarStock(int stock) {

        if (stock < 0 || stock > STOCK_MAXIMO) {
            throw new IllegalArgumentException(
                    "El stock debe estar entre 0 y "
                            + STOCK_MAXIMO + " unidades.");
        }
    }

    private static void validarCoherencia(int stock,
                                          EstadoLibro estado,
                                          Cliente cliente) {

        if (estado == null) {
            throw new IllegalArgumentException(
                    "El estado del libro no puede ser nulo.");
        }

        switch (estado) {

            case DISPONIBLE -> {
                if (stock <= 0 || cliente != null) {
                    throw new IllegalArgumentException(
                            "Un libro disponible debe tener stock positivo "
                                    + "y no tener un cliente asociado.");
                }
            }

            case VENDIDO -> {
                if (stock <= 0 || cliente == null) {
                    throw new IllegalArgumentException(
                            "Un libro vendido debe tener stock positivo "
                                    + "y un cliente asociado.");
                }
            }

            case AGOTADO -> {
                if (stock != 0) {
                    throw new IllegalArgumentException(
                            "Un libro agotado debe tener stock cero.");
                }
            }
        }
    }

    @Override
    public void agregarStock(int cantidad) {

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad a agregar debe ser positiva.");
        }

        if (cantidad > STOCK_MAXIMO - stock) {
            throw new IllegalArgumentException(
                    "La cantidad ingresada supera el límite general de stock.");
        }

        setStock(stock + cantidad);
    }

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
                    "Stock insuficiente. Unidades disponibles: " + stock);
        }

        setStock(stock - cantidad);
    }

    @Override
    public void avanzarEstado() {

        switch (estado) {

            case DISPONIBLE -> {

                if (cliente == null || stock <= 0) {
                    throw new IllegalStateException(
                            "Debe registrar una venta para cambiar "
                                    + "el estado a VENDIDO.");
                }

                estado = EstadoLibro.VENDIDO;
            }

            case VENDIDO -> {

                if (stock != 0) {
                    throw new IllegalStateException(
                            "No se puede agotar un libro que todavía tiene stock.");
                }

                estado = EstadoLibro.AGOTADO;
            }

            case AGOTADO -> throw new IllegalStateException(
                    "El libro ya se encuentra en el último estado.");
        }
    }

    void registrarSalida(Cliente comprador, int cantidad) {

        if (comprador == null) {
            throw new IllegalArgumentException(
                    "Debe indicar el cliente de la venta.");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad a vender debe ser positiva.");
        }

        if (estado == EstadoLibro.AGOTADO || cantidad > stock) {
            throw new IllegalStateException(
                    "Stock insuficiente. Unidades disponibles: " + stock);
        }

        cliente = comprador.copiar();

        if (estado == EstadoLibro.DISPONIBLE) {
            avanzarEstado();
        }

        stock -= cantidad;

        if (stock == 0) {
            avanzarEstado();
        }
    }

    @Override
    public abstract String obtenerDetalle();

    public abstract int calcularCostoVenta();

    public abstract Libro copiar();
}
