package org.duocexam.thereaderexam.model;

import java.time.LocalDateTime;

public class Venta {

    // Atributos

    private final Long id;
    private final Libro libro;
    private final Cliente cliente;
    private final int cantidad;
    private final int precioUnitario;
    private final LocalDateTime fecha;

    // Constructor interno

    private Venta(Long id, Libro libro, Cliente cliente,
                  int cantidad, int precioUnitario,
                  LocalDateTime fecha) {

        if (id != null && id <= 0) {

            throw new IllegalArgumentException(
                    "El identificador de la venta debe ser positivo.");
        }

        if (libro == null) {

            throw new IllegalArgumentException(
                    "La venta debe tener un libro asociado.");
        }

        if (cliente == null) {

            throw new IllegalArgumentException(
                    "La venta debe tener un cliente asociado.");
        }

        if (cantidad <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad de libros debe ser positiva.");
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
        this.libro = libro;
        this.cliente = cliente;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.fecha = fecha;
    }

    // Registro de una nueva venta

    public static Venta registrar(Libro libro,
                                  Cliente cliente,
                                  int cantidad) {

        if (libro == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un libro para realizar la venta.");
        }

        Venta venta = new Venta(
                null,
                libro,
                cliente,
                cantidad,
                libro.calcularCostoVenta(),
                LocalDateTime.now().withNano(0)
        );

        validarDisponibilidad(libro, cantidad);

        // Asociación del cliente comprador

        libro.setCliente(cliente);

        // Transición de DISPONIBLE a VENDIDO

        if (libro.getEstado() == EstadoLibro.DISPONIBLE) {

            libro.avanzarEstado();
        }

        // Actualización del inventario

        libro.descontarStock(cantidad);

        // Transición de VENDIDO a AGOTADO

        if (libro.getStock() == 0) {

            libro.avanzarEstado();
        }

        return venta;
    }

    // Reconstrucción de una venta almacenada en la BD

    public static Venta rehidratar(long id,
                                   Libro libro,
                                   Cliente cliente,
                                   int cantidad,
                                   int precioUnitario,
                                   LocalDateTime fecha) {

        return new Venta(
                id,
                libro,
                cliente,
                cantidad,
                precioUnitario,
                fecha
        );
    }

    // Validaciones internas

    private static void validarDisponibilidad(
            Libro libro, int cantidad) {

        if (libro.getEstado() == EstadoLibro.AGOTADO) {

            throw new IllegalStateException(
                    "No se puede vender un libro agotado.");
        }

        if (cantidad > libro.getStock()) {

            throw new IllegalStateException(
                    "Stock insuficiente. Unidades disponibles: "
                            + libro.getStock() + ".");
        }
    }

    // Getters

    public Long getId() {
        return id;
    }

    public Libro getLibro() {
        return libro;
    }

    public Cliente getCliente() {
        return cliente;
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

    // Comportamientos de la venta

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