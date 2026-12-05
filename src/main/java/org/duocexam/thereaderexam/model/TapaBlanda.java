package org.duocexam.thereaderexam.model;

public class TapaBlanda extends Libro implements DescuentoBolsillo {
    public static final int STOCK_MAXIMO_TAPA_BLANDA = 2000;
    private static final int PRECIO_BASE_TAPA_BLANDA = 8000;
    private static final int RECARGO_CLASICO = 3500;
    private static final int DESCUENTO_BOLSILLO = 2500;

    private String tipo;
    private String plastificado;
    private boolean descuentoBolsilloActivo;

    public TapaBlanda(String codigo, String nombre, String autor, String editorial,
                      int stock, EstadoLibro estado, Cliente cliente,
                      String tipo, String plastificado) {
        super(codigo, nombre, autor, editorial, stock, estado, cliente);
        setTipo(tipo);
        setPlastificado(plastificado);
        this.descuentoBolsilloActivo = "BOLSILLO".equals(this.tipo);
        validarTopeTapaBlanda(getStock());
    }

    private void validarTopeTapaBlanda(int cantidadStock) {
        if (cantidadStock > STOCK_MAXIMO_TAPA_BLANDA) {
            throw new IllegalArgumentException(
                    "El stock de Tapa blanda no puede superar las " + STOCK_MAXIMO_TAPA_BLANDA + " unidades.");
        }
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("El tipo no puede estar vacío.");
        }
        String normalizado = tipo.strip().toUpperCase();
        if (!normalizado.equals("BOLSILLO") && !normalizado.equals("CLASICO")) {
            throw new IllegalArgumentException("El tipo debe ser 'bolsillo' o 'clasico'.");
        }
        this.tipo = normalizado;
        if (!"BOLSILLO".equals(this.tipo)) {
            this.descuentoBolsilloActivo = false;
        }
    }

    public String getPlastificado() {
        return plastificado;
    }

    public void setPlastificado(String plastificado) {
        if (plastificado == null || plastificado.isBlank()) {
            throw new IllegalArgumentException("El plastificado no puede estar vacío.");
        }
        String normalizado = plastificado.strip().toUpperCase();
        if (!normalizado.equals("MATE")
                && !normalizado.equals("BRILLANTE")
                && !normalizado.equals("SIN LAMINAR")) {
            throw new IllegalArgumentException(
                    "El plastificado debe ser 'mate', 'brillante' o 'sin laminar'.");
        }
        this.plastificado = normalizado;
    }

    @Override
    public boolean isDescuentoBolsilloActivo() {
        return descuentoBolsilloActivo;
    }

    @Override
    public void setDescuentoBolsilloActivo(boolean descuentoBolsilloActivo) {
        if (descuentoBolsilloActivo && !"BOLSILLO".equals(tipo)) {
            throw new IllegalStateException(
                    "Solo se puede activar el descuento en libros de tipo 'bolsillo'.");
        }
        this.descuentoBolsilloActivo = descuentoBolsilloActivo;
    }

    @Override
    public void setStock(int stock) {
        validarTopeTapaBlanda(stock);
        super.setStock(stock);
    }

    @Override
    public int calcularCostoVenta() {
        int costo = PRECIO_BASE_TAPA_BLANDA;
        if ("CLASICO".equals(tipo)) {
            costo += RECARGO_CLASICO;
        } else if ("BOLSILLO".equals(tipo) && descuentoBolsilloActivo) {
            costo -= DESCUENTO_BOLSILLO;
        }
        return costo;
    }

    @Override
    public String obtenerDetalle() {
        return "Libro Tapa Blanda [" + getCodigo() + "] - " + getNombre()
                + " | Autor: " + getAutor()
                + " | Editorial: " + getEditorial()
                + " | Tipo: " + tipo.toLowerCase()
                + " | Plastificado: " + plastificado.toLowerCase()
                + " | Descuento bolsillo: " + (descuentoBolsilloActivo ? "activo" : "inactivo")
                + " | Stock: " + getStock()
                + " | Estado: " + getEstado()
                + " | Costo venta: $" + calcularCostoVenta();
    }
}