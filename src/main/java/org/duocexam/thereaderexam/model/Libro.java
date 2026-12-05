package org.duocexam.thereaderexam.model;

import org.duocexam.thereaderexam.interfaces.Vendible;

public abstract class Libro implements Vendible {

    private static final int STOCK_MAXIMO = 10000;
    private static final int PRECIO_MAXIMO = 1000000;

    private final String codigo;
    private String nombre;
    private String autor;
    private String editorial;
    private int stock;
    private int precioBase;
    private EstadoLibro estado;

    // Constructor
    protected Libro(String codigo, String nombre,
                    String autor, String editorial,
                    int stock, int precioBase) {

        if (codigo == null ||
                !codigo.matches("[A-Z]{3}[0-9]{3}")) {
            throw new IllegalArgumentException(
                    "El código debe tener 3 letras mayúsculas y 3 dígitos.");
        }

        this.codigo = codigo;

        setNombre(nombre);
        setAutor(autor);
        setEditorial(editorial);
        setPrecioBase(precioBase);

        validarStock(stock);
        this.stock = stock;

        this.estado = stock == 0
                ? EstadoLibro.AGOTADO
                : EstadoLibro.DISPONIBLE;
    }

    // Métodos de validación
    private static String validarTexto(String valor,
                                       int maximo,
                                       String campo) {

        if (valor == null || valor.isBlank()
                || valor.strip().length() > maximo) {

            throw new IllegalArgumentException(
                    campo + " debe tener entre 1 y "
                            + maximo + " caracteres.");
        }

        return valor.strip();
    }

    private static void validarStock(int stock) {

        if (stock < 0 || stock > STOCK_MAXIMO) {
            throw new IllegalArgumentException(
                    "El stock debe estar entre 0 y 10000.");
        }
    }

    // Getters y setters
    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = validarTexto(nombre, 150, "Nombre");
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = validarTexto(autor, 150, "Autor");
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = validarTexto(
                editorial, 100, "Editorial");
    }

    public int getStock() {
        return stock;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {

        if (precioBase < 1 || precioBase > PRECIO_MAXIMO) {
            throw new IllegalArgumentException(
                    "El precio debe estar entre 1 y 1000000 pesos.");
        }

        this.precioBase = precioBase;
    }

    public EstadoLibro getEstado() {
        return estado;
    }

    // Operaciones de inventario
    public void ajustarStock(int nuevoStock) {

        validarStock(nuevoStock);

        if (nuevoStock == stock) {
            return;
        }

        stock = nuevoStock;

        estado = stock == 0
                ? EstadoLibro.AGOTADO
                : EstadoLibro.DISPONIBLE;
    }

    public void reponer(int cantidad) {

        if (cantidad <= 0
                || cantidad > STOCK_MAXIMO - stock) {

            throw new IllegalArgumentException(
                    "Cantidad de reposición inválida.");
        }

        ajustarStock(stock + cantidad);
    }

    // Sobrecarga de métodos
    public void vender() {
        vender(1);
    }

    public void vender(int cantidad) {

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser positiva.");
        }

        if (cantidad > stock) {
            throw new IllegalStateException(
                    "Stock insuficiente.");
        }

        stock -= cantidad;

        estado = stock == 0
                ? EstadoLibro.VENDIDO
                : EstadoLibro.DISPONIBLE;
    }

    // Comportamiento que implementarán las clases hijas
    @Override
    public abstract int calcularPrecioUnitario();

}



