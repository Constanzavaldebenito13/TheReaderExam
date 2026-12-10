package org.duocexam.thereaderexam.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Venta {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    // Atributos

    private final Libro libro;
    private final Cliente cliente;
    private final int cantidad;
    private final int precioUnitario;   // se congela al crear la venta
    private final LocalDateTime fecha;
    private boolean confirmada;

    // Constructor

    public Venta(Libro libro, Cliente cliente, int cantidad) {

        if (libro == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un libro para realizar la venta.");
        }

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Debe indicar el cliente de la venta.");
        }

        validarCantidad(libro, cantidad);

        this.libro = libro;
        this.cliente = cliente;
        this.cantidad = cantidad;
        this.precioUnitario = libro.calcularCostoVenta();
        this.fecha = LocalDateTime.now();
        this.confirmada = false;
    }

    // Getters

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

    public boolean isConfirmada() {
        return confirmada;
    }

    // Cálculos

    public int calcularTotal() {
        return precioUnitario * cantidad;
    }

    // Validaciones internas

    private static void validarCantidad(Libro libro, int cantidad) {

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad a vender debe ser mayor a cero.");
        }

        if (libro.getEstado() == EstadoLibro.AGOTADO
                || libro.getStock() == 0) {
            throw new IllegalStateException(
                    "El libro está agotado y no se puede vender.");
        }

        if (cantidad > libro.getStock()) {
            throw new IllegalStateException(
                    "Stock insuficiente. Unidades disponibles: "
                            + libro.getStock() + ".");
        }
    }

    // Operación principal

    // Aplica la venta sobre el libro: descuenta stock y registra al cliente.

    public void confirmar() {

        if (confirmada) {
            throw new IllegalStateException(
                    "Esta venta ya fue confirmada.");
        }

        // Se revalida porque el stock pudo cambiar desde que se creó la venta
        validarCantidad(libro, cantidad);

        libro.descontarStock(cantidad);
        libro.setCliente(cliente);

        confirmada = true;
    }

    public String obtenerResumen() {

        return "Venta [" + fecha.format(FORMATO_FECHA) + "]"
                + " | Libro: " + libro.getCodigo()
                + " - " + libro.getNombre()
                + " | Cliente: " + cliente.getNombreCompleto()
                + " (" + cliente.getRut() + ")"
                + " | Cantidad: " + cantidad
                + " | Precio unitario: $" + precioUnitario
                + " | Total: $" + calcularTotal()
                + " | " + (confirmada ? "Confirmada" : "Pendiente");
    }
}