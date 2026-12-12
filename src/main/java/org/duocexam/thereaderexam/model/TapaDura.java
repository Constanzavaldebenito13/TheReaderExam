package org.duocexam.thereaderexam.model;

import java.util.Locale;

public class TapaDura extends Libro implements DescuentoClasico {

    public static final int STOCK_MAXIMO_TAPA_DURA = 1000;

    private static final int PRECIO_BASE_TAPA_DURA = 12000;
    private static final int RECARGO_EDICION_ESPECIAL = 6000;
    private static final int DESCUENTO_CLASICO = 3000;

    private static final String TIPO_CLASICO = "CLASICO";
    private static final String TIPO_EDICION_ESPECIAL = "EDICION ESPECIAL";

    private String tipo;
    private String cubierta;

    public TapaDura(String codigo, String nombre, String autor,
                    String editorial, int stock, EstadoLibro estado,
                    String tipo, String cubierta) {

        this(codigo, nombre, autor, editorial,
                stock, estado, null, tipo, cubierta);
    }

    public TapaDura(String codigo, String nombre, String autor,
                    String editorial, int stock, EstadoLibro estado,
                    Cliente cliente, String tipo, String cubierta) {

        super(codigo, nombre, autor, editorial, stock, estado, cliente);

        validarTopeTapaDura(stock);

        setTipo(tipo);
        setCubierta(cubierta);
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {

        String normalizado = normalizarTexto(tipo, "El tipo");

        this.tipo = switch (normalizado) {

            case "CLASICO", "CLÁSICO" -> TIPO_CLASICO;

            case "EDICION ESPECIAL", "EDICIÓN ESPECIAL" ->
                    TIPO_EDICION_ESPECIAL;

            default -> throw new IllegalArgumentException(
                    "El tipo debe ser 'clásico' o 'edición especial'.");
        };
    }

    public String getCubierta() {
        return cubierta;
    }

    public void setCubierta(String cubierta) {

        String normalizado = normalizarTexto(cubierta, "La cubierta");

        this.cubierta = switch (normalizado) {

            case "SI", "SÍ" -> "SI";

            case "NO" -> "NO";

            default -> throw new IllegalArgumentException(
                    "La cubierta debe ser 'sí' o 'no'.");
        };
    }

    @Override
    public boolean isDescuentoClasicoActivo() {
        return TIPO_CLASICO.equals(tipo);
    }

    private static String normalizarTexto(String texto, String campo) {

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
                            + STOCK_MAXIMO_TAPA_DURA + " unidades.");
        }
    }

    @Override
    public void setStock(int stock) {

        validarTopeTapaDura(stock);

        super.setStock(stock);
    }

    @Override
    public int calcularCostoVenta() {

        if (isDescuentoClasicoActivo()) {
            return PRECIO_BASE_TAPA_DURA - DESCUENTO_CLASICO;
        }

        return PRECIO_BASE_TAPA_DURA + RECARGO_EDICION_ESPECIAL;
    }

    @Override
    public String obtenerDetalle() {

        Cliente cliente = getCliente();

        return "Libro Tapa Dura [" + getCodigo() + "]"
                + " - " + getNombre()
                + " | Autor: " + getAutor()
                + " | Editorial: " + getEditorial()
                + " | Tipo: " + tipo.toLowerCase(Locale.ROOT)
                + " | Cubierta: " + cubierta.toLowerCase(Locale.ROOT)
                + " | Descuento clásico: "
                + (isDescuentoClasicoActivo() ? "activo" : "inactivo")
                + " | Stock: " + getStock()
                + " | Estado: " + getEstado()
                + " | Cliente: "
                + (cliente == null ? "Sin asignar" : cliente)
                + " | Costo venta: $" + calcularCostoVenta();
    }

    @Override
    public TapaDura copiar() {

        return new TapaDura(
                getCodigo(),
                getNombre(),
                getAutor(),
                getEditorial(),
                getStock(),
                getEstado(),
                getCliente(),
                tipo,
                cubierta
        );
    }
}
