
package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.conexion.ConexionBD;
import org.duocexam.thereaderexam.model.Libro;
import org.duocexam.thereaderexam.model.TapaBlanda;
import org.duocexam.thereaderexam.model.TapaDura;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLLibroDAO implements LibroDao {

    private static final String SELECT_ALL =
            "SELECT " + LibroMapper.COLUMNAS + " FROM libro l" + LibroMapper.JOINS
                    + " ORDER BY l.codigo";

    private static final String SELECT_BY_CODIGO =
            "SELECT " + LibroMapper.COLUMNAS + " FROM libro l" + LibroMapper.JOINS
                    + " WHERE l.codigo = ?";

    private static final String EXISTS =
            "SELECT 1 FROM libro WHERE codigo = ?";

    private static final String INSERT_LIBRO =
            "INSERT INTO libro (codigo, nombre, autor, editorial, stock, estado, "
                    + "clase_libro, rut_cliente) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String INSERT_TAPABLANDA =
            "INSERT INTO tapa_blanda (codigo, tipo, plastificado) VALUES (?, ?, ?)";

    private static final String INSERT_TAPADURA =
            "INSERT INTO tapa_dura (codigo, tipo, cubierta) VALUES (?, ?, ?)";

    private static final String UPDATE_LIBRO =
            "UPDATE libro SET nombre = ?, autor = ?, editorial = ?, stock = ?, "
                    + "estado = ?, rut_cliente = ? WHERE codigo = ?";

    private static final String UPDATE_TAPABLANDA =
            "UPDATE tapa_blanda SET tipo = ?, plastificado = ? WHERE codigo = ?";

    private static final String UPDATE_TAPADURA =
            "UPDATE tapa_dura SET tipo = ?, cubierta = ? WHERE codigo = ?";

    private static final String DELETE =
            "DELETE FROM libro WHERE codigo = ?";

    public MySQLLibroDAO() {
    }

    @Override
    public List<Libro> obtenerTodos() {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            List<Libro> libros = new ArrayList<>();

            while (rs.next()) {
                libros.add(LibroMapper.mapear(rs));
            }

            return libros;

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron obtener los libros", e);
        }
    }

    @Override
    public Optional<Libro> buscarPorCodigo(String codigo) {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_CODIGO)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(LibroMapper.mapear(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo buscar el libro " + codigo, e);
        }
    }

    @Override
    public boolean existe(String codigo) {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(EXISTS)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo verificar el libro " + codigo, e);
        }
    }

    @Override
    public void insertar(Libro libro) {
        if (libro == null) {
            throw new IllegalArgumentException("El libro no puede ser nulo");
        }

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try {
                insertar(con, libro);
                con.commit();

            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new PersistenciaException(
                    "No se pudo insertar el libro " + libro.getCodigo(), e);
        }}

    @Override
    public void actualizar(Libro libro) {
        if (libro == null) {
            throw new IllegalArgumentException("El libro no puede ser nulo");
        }

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try {
                actualizar(con, libro);
                con.commit();

            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar el libro " + libro.getCodigo(), e);
        } catch (RuntimeException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar el libro " + libro.getCodigo(), e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {

            ps.setString(1, codigo);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe el libro " + codigo);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo eliminar el libro " + codigo, e);
        }
    }

    static void insertar(Connection con, Libro libro) throws SQLException {
        if (!(libro instanceof TapaBlanda) && !(libro instanceof TapaDura)) {
            throw new IllegalArgumentException(
                    "Tipo de libro no soportado: "
                            + libro.getClass().getSimpleName());
        }

        try (PreparedStatement ps = con.prepareStatement(INSERT_LIBRO)) {
            ps.setString(1, libro.getCodigo());
            ps.setString(2, libro.getNombre());
            ps.setString(3, libro.getAutor());
            ps.setString(4, libro.getEditorial());
            ps.setInt(5, libro.getStock());
            ps.setString(6, libro.getEstado().name());
            ps.setString(7,
                    libro instanceof TapaBlanda ? "TAPA_BLANDA" : "TAPA_DURA");
            ps.setString(8, rutCliente(libro));
            ps.executeUpdate();
        }

        if (libro instanceof TapaBlanda blanda) {
            try (PreparedStatement ps = con.prepareStatement(INSERT_TAPABLANDA)) {
                ps.setString(1, blanda.getCodigo());
                ps.setString(2, blanda.getTipo());
                ps.setString(3, blanda.getPlastificado());
                ps.executeUpdate();
            }

        } else if (libro instanceof TapaDura dura) {
            try (PreparedStatement ps = con.prepareStatement(INSERT_TAPADURA)) {
                ps.setString(1, dura.getCodigo());
                ps.setString(2, dura.getTipo());
                ps.setString(3, dura.getCubierta());
                ps.executeUpdate();
            }
        }
    }

    static void actualizar(Connection con, Libro libro) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(UPDATE_LIBRO)) {
            ps.setString(1, libro.getNombre());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getEditorial());
            ps.setInt(4, libro.getStock());
            ps.setString(5, libro.getEstado().name());
            ps.setString(6, rutCliente(libro));
            ps.setString(7, libro.getCodigo());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException(
                        "No existe el libro " + libro.getCodigo());
            }
        }

        if (libro instanceof TapaBlanda blanda) {
            try (PreparedStatement ps = con.prepareStatement(UPDATE_TAPABLANDA)) {
                ps.setString(1, blanda.getTipo());
                ps.setString(2, blanda.getPlastificado());
                ps.setString(3, blanda.getCodigo());
                ps.executeUpdate();
            }

        } else if (libro instanceof TapaDura dura) {
            try (PreparedStatement ps = con.prepareStatement(UPDATE_TAPADURA)) {
                ps.setString(1, dura.getTipo());
                ps.setString(2, dura.getCubierta());
                ps.setString(3, dura.getCodigo());
                ps.executeUpdate();
            }
        }
    }

    private static String rutCliente(Libro libro) {
        return libro.getCliente() == null
                ? null
                : libro.getCliente().getRut();
    }
}
