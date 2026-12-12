package org.duocexam.thereaderexam.model;

import java.time.LocalDateTime;

public class Venta {

    public static final int MAXIMO_LIBROS_POR_CLIENTE = 5;

    private final Long id;
    private final Libro libro;
    private final Cliente cliente;
    private final int cantidad;
    private final int precioUnitario;
    private final LocalDateTime fecha;

    private Venta(Long id, Libro libro, Cliente cliente,
                  int cantidad, int precioUnitario,
                  LocalDateTime fecha) {

        if (id != null && id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de la venta debe ser positivo.");
        }

        if (libro == null || cliente == null) {
            throw new IllegalArgumentException(
                    "La venta debe tener un libro y un cliente asociados.");
        }

        if (cantidad <= 0 || cantidad > MAXIMO_LIBROS_POR_CLIENTE) {
            throw new IllegalArgumentException(
                    "La cantidad de una venta debe estar entre 1 y 5.");
        }

        if (precioUnitario <= 0) {
            throw new IllegalArgumentException(
                    "El precio unitario debe ser positivo.");
        }

        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha de venta es obligatoria.");
        }

        this.id = id;
        this.libro = libro.copiar();
        this.cliente = cliente.copiar();
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.fecha = fecha;
    }

    public static void validarLimite(long unidadesCompradas, int cantidad) {

        if (unidadesCompradas < 0) {
            throw new IllegalArgumentException(
                    "El acumulado de compras no puede ser negativo.");
        }

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad a vender debe ser positiva.");
        }

        if (unidadesCompradas >= MAXIMO_LIBROS_POR_CLIENTE
                || cantidad > MAXIMO_LIBROS_POR_CLIENTE - unidadesCompradas) {

            long restantes = Math.max(
                    0, MAXIMO_LIBROS_POR_CLIENTE - unidadesCompradas);

            throw new IllegalStateException(
                    "El cliente no puede superar los 5 libros comprados. "
                            + "Unidades compradas: " + unidadesCompradas
                            + ". Unidades restantes: " + restantes + ".");
        }
    }

    public static Venta registrar(Libro libro, Cliente cliente,
                                  int cantidad, long unidadesCompradas) {

        if (libro == null || cliente == null) {
            throw new IllegalArgumentException(
                    "Debe indicar el libro y el cliente de la venta.");
        }

        validarLimite(unidadesCompradas, cantidad);

        if (libro.getEstado() == EstadoLibro.AGOTADO
                || cantidad > libro.getStock()) {

            throw new IllegalStateException(
                    "Stock insuficiente. Unidades disponibles: "
                            + libro.getStock());
        }

        Venta venta = new Venta(
                null,
                libro,
                cliente,
                cantidad,
                libro.calcularCostoVenta(),
                LocalDateTime.now().withNano(0)
        );

        libro.registrarSalida(cliente, cantidad);

        return venta;
    }

    public static Venta rehidratar(long id, Libro libro, Cliente cliente,
                                   int cantidad, int precioUnitario,
                                   LocalDateTime fecha) {

        return new Venta(
                id, libro, cliente, cantidad, precioUnitario, fecha);
    }

    public Long getId() {
        return id;
    }

    public Libro getLibro() {
        return libro.copiar();
    }

    public Cliente getCliente() {
        return cliente.copiar();
    }

    public int getCantidad() {
        return cantidad;
    }

    public int getPrecioUnitario() {
        return precioUnitario;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public long calcularTotal() {
        return (long) cantidad * precioUnitario;
    }

    public String obtenerDetalle() {

        return "Venta: "
                + (id == null ? "Pendiente de persistencia" : id)
                + " | Libro: " + libro.getCodigo()
                + " - " + libro.getNombre()
                + " | Cliente: " + cliente.getNombreCompleto()
                + " | RUT: " + cliente.getRut()
                + " | Cantidad: " + cantidad
                + " | Precio unitario: $" + precioUnitario
                + " | Total: $" + calcularTotal()
                + " | Fecha: " + fecha;
    }
}