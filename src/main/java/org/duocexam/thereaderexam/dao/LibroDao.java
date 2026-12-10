package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Libro;

import java.util.List;

public interface LibroDao {

    List<Libro> obtenerTodos() throws PersistenciaException;


    void insertar(Libro libro) throws PersistenciaException;


    void actualizar(Libro libro) throws PersistenciaException;


    void eliminar(int id) throws PersistenciaException;
}


