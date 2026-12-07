
package org.duocexam.thereaderexam.model;

import java.util.Locale;

public class TapaBlanda extends Libro implements DescuentoBolsillo {

    // Constantes del negocio

    public static final int STOCK_MAXIMO_TAPA_BLANDA = 2000;

    private static final int PRECIO_BASE_TAPA_BLANDA = 8000;
    private static final int RECARGO_CLASICO = 3500;
    private static final int DESCUENTO_BOLSILLO = 2500;

    private static final String TIPO_BOLSILLO = "BOLSILLO";
    private static final String TIPO_CLASICO = "CLASICO";

    // Atributos propios

    private String tipo;
    private String plastificado;
    private boolean descuentoBolsilloActivo;

    // Constructor en caso de que aun no se haya vendido a algun cliente

    public TapaBlanda(String codigo, String nombre, String autor, String editorial,
                      int stock, EstadoLibro estado,
                      String tipo, String plastificado) {
        this(codigo, nombre, autor, editorial, stock, estado, null, tipo, plastificado);
    }



    // Constructor

    public TapaBlanda(String codigo, String nombre, String autor,
                      String editorial, int stock,
                      EstadoLibro estado, Cliente cliente,
                      String tipo, String plastificado) {

        super(codigo, nombre, autor, editorial,
                stock, estado, cliente);

        validarTopeTapaBlanda(stock);

        setTipo(tipo);
        setPlastificado(plastificado);

        setDescuentoBolsilloActivo(
                TIPO_BOLSILLO.equals(this.tipo));
    }

    // Getters y setters

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {

        String normalizado = normalizarTexto(tipo, "El tipo");

        if (!TIPO_BOLSILLO.equals(normalizado)
                && !TIPO_CLASICO.equals(normalizado)) {

            throw new IllegalArgumentException(
                    "El tipo debe ser 'bolsillo' o 'clasico'.");
        }

        this.tipo = normalizado;

        if (!TIPO_BOLSILLO.equals(this.tipo)) {
            this.descuentoBolsilloActivo = false;
        }
    }

    public String getPlastificado() {
        return plastificado;
    }

    public void setPlastificado(String plastificado) {

        String normalizado = normalizarTexto(
                plastificado, "El plastificado");

        switch (normalizado) {

            case "MATE", "BRILLANTE", "SIN LAMINAR":
                this.plastificado = normalizado;
                break;

            default:
                throw new IllegalArgumentException(
                        "El plastificado debe ser 'mate', "
                                + "'brillante' o 'sin laminar'.");
        }
    }

    // Implementación de la interfaz DescuentoBolsillo

    @Override
    public boolean isDescuentoBolsilloActivo() {
        return descuentoBolsilloActivo;
    }

    @Override
    public void setDescuentoBolsilloActivo(
            boolean descuentoBolsilloActivo) {

        if (descuentoBolsilloActivo
                && !TIPO_BOLSILLO.equals(tipo)) {

            throw new IllegalStateException(
                    "Solo se puede activar el descuento bolsillo "
                            + "en libros de tipo bolsillo.");
        }

        this.descuentoBolsilloActivo = descuentoBolsilloActivo;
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

    private static void validarTopeTapaBlanda(int stock) {

        if (stock > STOCK_MAXIMO_TAPA_BLANDA) {

            throw new IllegalArgumentException(
                    "El stock de tapa blanda no puede superar las "
                            + STOCK_MAXIMO_TAPA_BLANDA
                            + " unidades.");
        }
    }

    // Especialización del control de inventario

    @Override
    public void setStock(int stock) {

        validarTopeTapaBlanda(stock);

        super.setStock(stock);
    }

    // Comportamientos polimórficos

    @Override
    public int calcularCostoVenta() {

        int costo = PRECIO_BASE_TAPA_BLANDA;

        if (TIPO_CLASICO.equals(tipo)) {

            costo += RECARGO_CLASICO;

        } else if (TIPO_BOLSILLO.equals(tipo)
                && descuentoBolsilloActivo) {

            costo -= DESCUENTO_BOLSILLO;
        }

        return costo;
    }

    @Override
    public String obtenerDetalle() {

        return "Libro Tapa Blanda [" + getCodigo() + "]"
                + " - " + getNombre()
                + " | Autor: " + getAutor()
                + " | Editorial: " + getEditorial()
                + " | Tipo: " + tipo.toLowerCase(Locale.ROOT)
                + " | Plastificado: "
                + plastificado.toLowerCase(Locale.ROOT)
                + " | Descuento bolsillo: "
                + (descuentoBolsilloActivo ? "activo" : "inactivo")
                + " | Stock: " + getStock()
                + " | Estado: " + getEstado()
                + " | Costo venta: $" + calcularCostoVenta();
    }
}
