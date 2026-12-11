package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Cliente;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ClienteMapper {

    private ClienteMapper() {
    }


    public static Cliente mapear(ResultSet rs) throws SQLException {
        return mapear(rs, "");
    }


    public static Cliente mapear(ResultSet rs, String prefijo) throws SQLException {
        String rut = rs.getString(prefijo + "rut");
        if (rut == null) {
            return null;
        }
        String nombreCompleto = rs.getString(prefijo + "nombre_completo");
        String telefono = rs.getString(prefijo + "telefono");
        return new Cliente(rut, nombreCompleto, telefono);
    }
}