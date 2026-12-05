package org.duocexam.thereaderexam.model;

public class TapaDura extends Libro {

    public TapaDura(String codigo, String nombre,
                    String autor, String editorial,
                    int stock, int precioBase) {

        super(codigo, nombre, autor, editorial,
                stock, precioBase);
    }

    @Override
    public int calcularPrecioUnitario() {
        return getPrecioBase();
    }

}