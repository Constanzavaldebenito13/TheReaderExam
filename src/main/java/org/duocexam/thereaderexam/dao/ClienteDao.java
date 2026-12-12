package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDao {

    List<Cliente> obtenerTodos();

    Optional<Cliente> buscarPorRut(String rut);

    boolean existe(String rut);

    void insertar(Cliente cliente);

    void actualizar(Cliente cliente);

    void eliminar(String rut);
}