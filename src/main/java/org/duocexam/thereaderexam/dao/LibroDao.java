package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Libro;

import java.util.List;
import java.util.Optional;

public interface LibroDao {

    List<Libro> obtenerTodos() throws PersistenciaException;

    Optional<Libro> buscarPorCodigo(String codigo) throws PersistenciaException;

    boolean existe(String codigo) throws PersistenciaException;

    /** Inserta el libro y su subtipo (tapa blanda / tapa dura) en una sola transacción. */
    void insertar(Libro libro) throws PersistenciaException;

    /** Actualiza el libro y su subtipo. El código y el formato no se pueden cambiar. */
    void actualizar(Libro libro) throws PersistenciaException;

    /** La clave primaria de libro es el código (ej: TRD101), no un número. */
    void eliminar(String codigo) throws PersistenciaException;
}

