package org.duocexam.thereaderexam.model;

public interface GestionableLibro {

    void agregarStock(int cantidad);

    void descontarStock(int cantidad);

    void avanzarEstado();

    String obtenerDetalle();
}
