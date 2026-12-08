package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Cliente;
import org.duocexam.thereaderexam.model.EstadoLibro;

public class MySQLLibroDAO {
    private static final String SELECT_ALL = "SELECT * FROM libro";
    private static final String INSERT_TAPABLANDA = "INSERT INTO libro (algo va aqui,nombre,autor,editorial,stock,estado,cliente,tipo,plastificado,descuentoBolsilloActivo) VALUES (1,)";
    private static final String INSERT_TAPADURA = "INSERT INTO libro (algo va aqui ,nombre,autor,editorial,stock,estado,cliente,tipo,cubierta,descuentoClasicoActivado) VALUES (1,)";
    private static final String UPDATE_TAPABLANDA = "UPDATE libro SET WHERE codigo = ? ";
    private static final String UPDATE_TAPADURA = "UPDATE libro SET  WHERE codigo= ? ";
    private static final String DELETE = "DELETE FROM libro WHERE codigo = ?";

    public MySQLLibroDAO(){
    }



}

