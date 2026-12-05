package org.duocexam.thereaderexam.model;

import org.duocexam.thereaderexam.interfaces.Descontable;

public class TapaBlanda extends Libro implements Descontable {

    public TapaBlanda(String codigo, String nombre,
                      String autor, String editorial,
                      int stock, int precioBase){

        super(codigo, nombre,
                autor, editorial,
                stock, precioBase);
    }

    @Override
    public int calcularDescuento(){
        return (getPrecioBase() + 5) / 10;
    }

    @Override
    public int calcularPrecioUnitario(){
        return getPrecioBase() - calcularDescuento();
    }
}
