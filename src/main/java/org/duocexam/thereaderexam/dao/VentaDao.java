package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Cliente;
import org.duocexam.thereaderexam.model.Venta;

import java.util.List;

public interface VentaDao {

    Venta registrar(String codigo, Cliente cliente, int cantidad);

    long contarUnidadesCompradas(String rut);

    List<Venta> obtenerTodos();
}
