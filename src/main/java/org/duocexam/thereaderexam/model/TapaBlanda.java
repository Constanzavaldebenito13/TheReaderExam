package org.duocexam.thereaderexam.model;

import java.util.Locale;

public class TapaBlanda extends Libro implements DescuentoBolsillo {

    public static final int STOCK_MAXIMO_TAPA_BLANDA = 2000;

    private static final int PRECIO_BASE_TAPA_BLANDA = 8000;
    private static final int RECARGO_CLASICO = 3500;
    private static final int DESCUENTO_BOLSILLO = 2500;

    private static final String TIPO_BOLSILLO = "BOLSILLO";
    private static final String TIPO_CLASICO = "CLASICO";

    private String tipo;
    private String plastificado;

    public TapaBlanda(String codigo, String nombre, String autor,
                      String editorial, int stock, EstadoLibro estado,
                      String tipo, String plastificado) {

        this(codigo, nombre, autor, editorial,
                stock, estado, null, tipo, plastificado);
    }

    public TapaBlanda(String codigo, String nombre, String autor,
                      String editorial, int stock, EstadoLibro estado,
                      Cliente cliente, String tipo, String plastificado) {

        super(codigo, nombre, autor, editorial, stock, estado, cliente);

        validarTopeTapaBlanda(stock);

        setTipo(tipo);
        setPlastificado(plastificado);
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {

        String normalizado = normalizarTexto(tipo, "El tipo");

        this.tipo = switch (normalizado) {

            case "BOLSILLO" -> TIPO_BOLSILLO;

            case "CLASICO", "CLÁSICO" -> TIPO_CLASICO;

            default -> throw new IllegalArgumentException(
                    "El tipo debe ser 'bolsillo' o 'clásico'.");
        };
    }

    public String getPlastificado() {
        return plastificado;
    }

    public void setPlastificado(String plastificado) {

        String normalizado = normalizarTexto(
                plastificado, "El plastificado");

        this.plastificado = switch (normalizado) {

            case "MATE", "BRILLANTE", "SIN LAMINAR" -> normalizado;

            default -> throw new IllegalArgumentException(
                    "El plastificado debe ser 'mate', "
                            + "'brillante' o 'sin laminar'.");
        };
    }

    @Override
    public boolean isDescuentoBolsilloActivo() {
        return TIPO_BOLSILLO.equals(tipo);
    }

    private static String normalizarTexto(String texto, String campo) {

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
                            + STOCK_MAXIMO_TAPA_BLANDA + " unidades.");
        }
    }

    @Override
    public void setStock(int stock) {

        validarTopeTapaBlanda(stock);

        super.setStock(stock);
    }

    @Override
    public int calcularCostoVenta() {

        if (isDescuentoBolsilloActivo()) {
            return PRECIO_BASE_TAPA_BLANDA - DESCUENTO_BOLSILLO;
        }

        return PRECIO_BASE_TAPA_BLANDA + RECARGO_CLASICO;
    }

    @Override
    public String obtenerDetalle() {

        Cliente cliente = getCliente();

        return "Libro Tapa Blanda [" + getCodigo() + "]"
                + " - " + getNombre()
                + " | Autor: " + getAutor()
                + " | Editorial: " + getEditorial()
                + " | Tipo: " + tipo.toLowerCase(Locale.ROOT)
                + " | Plastificado: "
                + plastificado.toLowerCase(Locale.ROOT)
                + " | Descuento bolsillo: "
                + (isDescuentoBolsilloActivo() ? "activo" : "inactivo")
                + " | Stock: " + getStock()
                + " | Estado: " + getEstado()
                + " | Cliente: "
                + (cliente == null ? "Sin asignar" : cliente)
                + " | Costo venta: $" + calcularCostoVenta();
    }

    @Override
    public TapaBlanda copiar() {

        return new TapaBlanda(
                getCodigo(),
                getNombre(),
                getAutor(),
                getEditorial(),
                getStock(),
                getEstado(),
                getCliente(),
                tipo,
                plastificado
        );
    }
}