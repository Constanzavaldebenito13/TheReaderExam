package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Libro;

import java.util.List;
import java.util.Optional;

public interface LibroDao {

    List<Libro> obtenerTodos();

    Optional<Libro> buscarPorCodigo(String codigo);

    boolean existe(String codigo);

    void insertar(Libro libro);

    void actualizar(Libro original, Libro cambios);

    void eliminar(String codigo);
}

