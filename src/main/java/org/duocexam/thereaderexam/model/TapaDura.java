package org.duocexam.thereaderexam.model;

public class TapaDura extends Libro implements DescuentoClasico {
    public static final int STOCK_MAXIMO_TAPA_DURA = 1000;
    private static final int PRECIO_BASE_TAPA_DURA = 12000;
    private static final int RECARGO_EDICION_ESPECIAL = 6000;
    private static final int DESCUENTO_CLASICO = 3000;

    private String tipo;
    private String cubierta;
    private boolean descuentoClasicoActivo;

    public TapaDura(String codigo, String nombre, String autor, String editorial,
                    int stock, EstadoLibro estado, Cliente cliente,
                    String tipo, String cubierta) {
        super(codigo, nombre, autor, editorial, stock, estado, cliente);
        setTipo(tipo);
        setCubierta(cubierta);
        this.descuentoClasicoActivo = "CLASICO".equals(this.tipo);
        validarTopeTapaDura(getStock());
    }

    private void validarTopeTapaDura(int cantidadStock) {
        if (cantidadStock > STOCK_MAXIMO_TAPA_DURA) {
            throw new IllegalArgumentException(
                    "El stock de Tapa dura no puede superar las " + STOCK_MAXIMO_TAPA_DURA + " unidades.");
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
        if (!normalizado.equals("EDICION ESPECIAL") && !normalizado.equals("CLASICO")) {
            throw new IllegalArgumentException("El tipo debe ser 'edicion especial' o 'clasico'.");
        }
        this.tipo = normalizado;
        if (!"CLASICO".equals(this.tipo)) {
            this.descuentoClasicoActivo = false;
        }
    }

    public String getCubierta() {
        return cubierta;
    }

    public void setCubierta(String cubierta) {
        if (cubierta == null || cubierta.isBlank()) {
            throw new IllegalArgumentException("La cubierta no puede estar vacía.");
        }
        String normalizado = cubierta.strip().toUpperCase();
        if (!normalizado.equals("CARTON")
                && !normalizado.equals("TELA")
                && !normalizado.equals("CUERO")) {
            throw new IllegalArgumentException(
                    "La cubierta debe ser 'carton', 'tela' o 'cuero'.");
        }
        this.cubierta = normalizado;
    }

    @Override
    public boolean isDescuentoClasicoActivo() {
        return descuentoClasicoActivo;
    }

    @Override
    public void setDescuentoClasicoActivo(boolean descuentoClasicoActivo) {
        if (descuentoClasicoActivo && !"CLASICO".equals(tipo)) {
            throw new IllegalStateException(
                    "Solo se puede activar el descuento en libros de tipo 'clasico'.");
        }
        this.descuentoClasicoActivo = descuentoClasicoActivo;
    }

    @Override
    public void setStock(int stock) {
        validarTopeTapaDura(stock);
        super.setStock(stock);
    }

    @Override
    public int calcularCostoVenta() {
        int costo = PRECIO_BASE_TAPA_DURA;
        if ("EDICION ESPECIAL".equals(tipo)) {
            costo += RECARGO_EDICION_ESPECIAL;
        } else if ("CLASICO".equals(tipo) && descuentoClasicoActivo) {
            costo -= DESCUENTO_CLASICO;
        }
        return costo;
    }

    @Override
    public String obtenerDetalle() {
        return "Libro Tapa Dura [" + getCodigo() + "] - " + getNombre()
                + " | Autor: " + getAutor()
                + " | Editorial: " + getEditorial()
                + " | Tipo: " + tipo.toLowerCase()
                + " | Cubierta: " + cubierta.toLowerCase()
                + " | Descuento clásico: " + (descuentoClasicoActivo ? "activo" : "inactivo")
                + " | Stock: " + getStock()
                + " | Estado: " + getEstado()
                + " | Costo venta: $" + calcularCostoVenta();
    }
}