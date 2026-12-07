
package org.duocexam.thereaderexam.model;

import java.util.Locale;

public class TapaDura extends Libro implements DescuentoClasico {

    // Constantes del negocio

    public static final int STOCK_MAXIMO_TAPA_DURA = 1000;

    private static final int PRECIO_BASE_TAPA_DURA = 12000;
    private static final int RECARGO_EDICION_ESPECIAL = 6000;
    private static final int DESCUENTO_CLASICO = 3000;

    private static final String TIPO_CLASICO = "CLASICO";
    private static final String TIPO_EDICION_ESPECIAL = "EDICION ESPECIAL";

    // Atributos propios

    private String tipo;
    private String cubierta;
    private boolean descuentoClasicoActivo;

    // Constructor en caso de que aun no se haya vendido a algun cliente

    public TapaDura(String codigo, String nombre, String autor, String editorial,
                    int stock, EstadoLibro estado,
                    String tipo, String cubierta) {
        this(codigo, nombre, autor, editorial, stock, estado, null, tipo, cubierta);
    }

    //Constructor

    public TapaDura(String codigo, String nombre, String autor,
                    String editorial, int stock,
                    EstadoLibro estado, Cliente cliente,
                    String tipo, String cubierta) {

        super(codigo, nombre, autor, editorial,
                stock, estado, cliente);

        setTipo(tipo);
        setCubierta(cubierta);

        setDescuentoClasicoActivo(
                TIPO_CLASICO.equals(this.tipo));

        validarTopeTapaDura(stock);
    }

    // Getters y setters

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {

        String normalizado = normalizarTexto(tipo, "El tipo");

        if (!TIPO_CLASICO.equals(normalizado)
                && !TIPO_EDICION_ESPECIAL.equals(normalizado)) {

            throw new IllegalArgumentException(
                    "El tipo debe ser 'clasico' o 'edicion especial'.");
        }

        this.tipo = normalizado;

        if (!TIPO_CLASICO.equals(this.tipo)) {
            this.descuentoClasicoActivo = false;
        }
    }

    public String getCubierta() {
        return cubierta;
    }

    public void setCubierta(String cubierta) {

        String normalizado = normalizarTexto(
                cubierta, "La cubierta");

        if (!normalizado.equals("SI") && !normalizado.equals("NO")) {
            throw new IllegalArgumentException("La cubierta debe ser 'si' o 'no'.");
        }
        this.cubierta = normalizado;
    }

    // Implementación de la interfaz DescuentoClasico

    @Override
    public boolean isDescuentoClasicoActivo() {
        return descuentoClasicoActivo;
    }

    @Override
    public void setDescuentoClasicoActivo(
            boolean descuentoClasicoActivo) {

        if (descuentoClasicoActivo
                && !TIPO_CLASICO.equals(tipo)) {

            throw new IllegalStateException(
                    "Solo se puede activar el descuento clásico "
                            + "en libros de tipo clásico.");
        }

        this.descuentoClasicoActivo = descuentoClasicoActivo;
    }

    // Validaciones internas

    private static String normalizarTexto(
            String texto, String campo) {

        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException(
                    campo + " es un campo obligatorio.");
        }

        return texto.strip().toUpperCase(Locale.ROOT);
    }

    private static void validarTopeTapaDura(int stock) {

        if (stock > STOCK_MAXIMO_TAPA_DURA) {

            throw new IllegalArgumentException(
                    "El stock de tapa dura no puede superar las "
                            + STOCK_MAXIMO_TAPA_DURA
                            + " unidades.");
        }
    }

    // Especialización del control de inventario

    @Override
    public void setStock(int stock) {

        validarTopeTapaDura(stock);

        super.setStock(stock);
    }

    // Comportamientos polimórficos

    @Override
    public int calcularCostoVenta() {

        int costo = PRECIO_BASE_TAPA_DURA;

        if (TIPO_EDICION_ESPECIAL.equals(tipo)) {

            costo += RECARGO_EDICION_ESPECIAL;

        } else if (TIPO_CLASICO.equals(tipo)
                && descuentoClasicoActivo) {

            costo -= DESCUENTO_CLASICO;
        }

        return costo;
    }

    @Override
    public String obtenerDetalle() {

        return "Libro Tapa Dura [" + getCodigo() + "]"
                + " - " + getNombre()
                + " | Autor: " + getAutor()
                + " | Editorial: " + getEditorial()
                + " | Tipo: " + tipo.toLowerCase(Locale.ROOT)
                + " | Cubierta: " + cubierta.toLowerCase(Locale.ROOT)
                + " | Descuento clásico: "
                + (descuentoClasicoActivo ? "activo" : "inactivo")
                + " | Stock: " + getStock()
                + " | Estado: " + getEstado()
                + " | Costo venta: $" + calcularCostoVenta();
    }
}
