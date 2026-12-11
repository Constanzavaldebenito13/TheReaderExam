package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.model.Cliente;
import org.duocexam.thereaderexam.model.EstadoLibro;
import org.duocexam.thereaderexam.model.Libro;
import org.duocexam.thereaderexam.model.TapaBlanda;
import org.duocexam.thereaderexam.model.TapaDura;

import java.sql.ResultSet;
import java.sql.SQLException;

public class LibroMapper {

    static final String COLUMNAS =
            "l.codigo, l.nombre, l.autor, l.editorial, l.stock, l.estado, l.clase_libro, "
                    + "c.rut AS cliente_rut, c.nombre_completo AS cliente_nombre_completo, "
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
        String nombre = rs.getString("nombre");
        String autor = rs.getString("autor");
        String editorial = rs.getString("editorial");
        int stock = rs.getInt("stock");
        EstadoLibro estado = EstadoLibro.valueOf(rs.getString("estado"));
        Cliente cliente = ClienteMapper.mapear(rs, "cliente_");

        String claseLibro = rs.getString("clase_libro");

        if ("TAPA_BLANDA".equals(claseLibro)) {

            String tipo = rs.getString("blanda_tipo");
            String plastificado = rs.getString("plastificado");
            return new TapaBlanda(codigo, nombre, autor, editorial,
                    stock, estado, cliente, tipo, plastificado);
        }

        if ("TAPA_DURA".equals(claseLibro)) {

            String tipo = rs.getString("dura_tipo");
            String cubierta = rs.getString("cubierta");
            return new TapaDura(codigo, nombre, autor, editorial,
                    stock, estado, cliente, tipo, cubierta);
        }

        throw new IllegalStateException(
                "Clase de libro desconocida en la base de datos: " + claseLibro);
    }
}