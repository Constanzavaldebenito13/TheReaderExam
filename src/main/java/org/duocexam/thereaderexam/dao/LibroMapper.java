package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Cliente;
import org.duocexam.thereaderexam.model.EstadoLibro;
import org.duocexam.thereaderexam.model.Libro;
import org.duocexam.thereaderexam.model.TapaBlanda;
import org.duocexam.thereaderexam.model.TapaDura;

import java.sql.ResultSet;
import java.sql.SQLException;

public final class LibroMapper {

    static final String COLUMNAS =
            "l.codigo, l.nombre, l.autor, l.editorial, "
                    + "l.stock, l.estado, l.clase_libro, "
                    + "c.rut AS cliente_rut, "
                    + "c.nombre_completo AS cliente_nombre_completo, "
                    + "c.telefono AS cliente_telefono, "
                    + "tb.tipo AS blanda_tipo, tb.plastificado, "
                    + "td.tipo AS dura_tipo, td.cubierta";

    static final String JOINS =
            " LEFT JOIN cliente c ON c.rut = l.rut_cliente"
                    + " LEFT JOIN tapa_blanda tb ON tb.codigo = l.codigo"
                    + " LEFT JOIN tapa_dura td ON td.codigo = l.codigo";

    private LibroMapper() {
    }

    public static Libro mapear(ResultSet rs) throws SQLException {

        String codigo = rs.getString("codigo");

        try {

            String nombre = rs.getString("nombre");
            String autor = rs.getString("autor");
            String editorial = rs.getString("editorial");
            int stock = rs.getInt("stock");

            EstadoLibro estado =
                    EstadoLibro.valueOf(rs.getString("estado"));

            Cliente cliente = ClienteMapper.mapear(rs, "cliente_");

            String clase = rs.getString("clase_libro");

            String tipoBlanda = rs.getString("blanda_tipo");
            String tipoDura = rs.getString("dura_tipo");

            if ("TAPA_BLANDA".equals(clase)
                    && tipoBlanda != null
                    && tipoDura == null) {

                return new TapaBlanda(
                        codigo, nombre, autor, editorial,
                        stock, estado, cliente,
                        tipoBlanda, rs.getString("plastificado")
                );
            }

            if ("TAPA_DURA".equals(clase)
                    && tipoDura != null
                    && tipoBlanda == null) {

                return new TapaDura(
                        codigo, nombre, autor, editorial,
                        stock, estado, cliente,
                        tipoDura, rs.getString("cubierta")
                );
            }

            throw new IllegalStateException(
                    "La especialización del libro es incorrecta.");

        } catch (IllegalArgumentException | IllegalStateException e) {

            throw new SQLException(
                    "El libro " + codigo
                            + " contiene datos inconsistentes.", e);
        }
    }
}