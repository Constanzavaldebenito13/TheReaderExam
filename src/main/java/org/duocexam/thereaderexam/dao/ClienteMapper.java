package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Cliente;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class ClienteMapper {

    private ClienteMapper() {
    }

    public static Cliente mapear(ResultSet rs) throws SQLException {
        return mapear(rs, "");
    }

    public static Cliente mapear(ResultSet rs, String prefijo)
            throws SQLException {

        String rut = rs.getString(prefijo + "rut");

        if (rut == null) {
            return null;
        }

        try {

            return new Cliente(
                    rut,
                    rs.getString(prefijo + "nombre_completo"),
                    rs.getString(prefijo + "telefono")
            );

        } catch (IllegalArgumentException e) {

            throw new SQLException(
                    "El cliente " + rut
                            + " contiene datos inválidos.", e);
        }
    }
}