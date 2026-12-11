package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDao {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;

    boolean existe(String rut) throws PersistenciaException;

    void insertar(Cliente cliente) throws PersistenciaException;


    void actualizar(Cliente cliente) throws PersistenciaException;

    void eliminar(String rut) throws PersistenciaException;
}