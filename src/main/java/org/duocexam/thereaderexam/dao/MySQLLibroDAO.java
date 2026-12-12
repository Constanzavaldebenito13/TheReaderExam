package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.conexion.ConexionBD;
import org.duocexam.thereaderexam.model.Cliente;
import org.duocexam.thereaderexam.model.EstadoLibro;
import org.duocexam.thereaderexam.model.Libro;
import org.duocexam.thereaderexam.model.TapaBlanda;
import org.duocexam.thereaderexam.model.TapaDura;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MySQLLibroDAO implements LibroDao {

    private static final String SELECT_ALL =
            "SELECT " + LibroMapper.COLUMNAS
                    + " FROM libro l" + LibroMapper.JOINS
                    + " ORDER BY l.codigo";

    private static final String SELECT_BY_CODIGO =
            "SELECT " + LibroMapper.COLUMNAS
                    + " FROM libro l" + LibroMapper.JOINS
                    + " WHERE l.codigo = ?";

    private static final String BLOQUEAR_LIBRO =
            "SELECT codigo FROM libro WHERE codigo = ? FOR UPDATE";

    private static final String INSERT_LIBRO =
            "INSERT INTO libro "
                    + "(codigo, nombre, autor, editorial, stock, "
                    + "estado, clase_libro, rut_cliente) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String INSERT_BLANDA =
            "INSERT INTO tapa_blanda "
                    + "(codigo, tipo, plastificado) VALUES (?, ?, ?)";

    private static final String INSERT_DURA =
            "INSERT INTO tapa_dura "
                    + "(codigo, tipo, cubierta) VALUES (?, ?, ?)";

    private static final String UPDATE_LIBRO =
            "UPDATE libro SET nombre = ?, autor = ?, editorial = ?, "
                    + "stock = ?, estado = ?, rut_cliente = ? "
                    + "WHERE codigo = ?";

    private static final String UPDATE_BLANDA =
            "UPDATE tapa_blanda SET tipo = ?, plastificado = ? "
                    + "WHERE codigo = ?";

    private static final String UPDATE_DURA =
            "UPDATE tapa_dura SET tipo = ?, cubierta = ? "
                    + "WHERE codigo = ?";

    private static final String DELETE =
            "DELETE FROM libro WHERE codigo = ?";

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

            throw PersistenciaException.desdeSQL(
                    "No se pudieron obtener los libros", e);
        }
    }

    @Override
    public Optional<Libro> buscarPorCodigo(String codigo) {

        validarCodigo(codigo);

        try (Connection con = ConexionBD.getConnection()) {

            return buscar(con, codigo);

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "No se pudo buscar el libro", e);
        }
    }

    @Override
    public boolean existe(String codigo) {
        return buscarPorCodigo(codigo).isPresent();
    }

    @Override
    public void insertar(Libro libro) {

        validarLibro(libro);

        Libro nuevo = libro.copiar();

        if (nuevo.getEstado() == EstadoLibro.VENDIDO
                || nuevo.getCliente() != null) {

            throw new IllegalArgumentException(
                    "Un libro nuevo no puede tener ventas previas.");
        }

        try {

            ConexionBD.enTransaccion(con -> {

                insertarPrincipal(con, nuevo);
                guardarSubtipo(con, nuevo, false);

                return null;
            });

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "Error al registrar el libro", e);
        }
    }

    @Override
    public void actualizar(Libro original, Libro cambios) {

        validarLibro(original);
        validarLibro(cambios);

        if (!original.getCodigo().equals(cambios.getCodigo())
                || original.getClass() != cambios.getClass()) {

            throw new IllegalArgumentException(
                    "El código y el formato del libro no pueden cambiar.");
        }

        Libro referencia = original.copiar();
        Libro propuesta = cambios.copiar();

        try {

            ConexionBD.enTransaccion(con -> {

                Libro actual = buscarBloqueado(
                        con, referencia.getCodigo());

                if (!mismosDatos(actual, referencia)) {

                    throw new IllegalStateException(
                            "El libro fue modificado por otra operación. "
                                    + "Recargue los datos antes de editar.");
                }

                actual.setNombre(propuesta.getNombre());
                actual.setAutor(propuesta.getAutor());
                actual.setEditorial(propuesta.getEditorial());
                actual.setStock(propuesta.getStock());

                if (actual instanceof TapaBlanda blanda
                        && propuesta instanceof TapaBlanda nueva) {

                    blanda.setTipo(nueva.getTipo());
                    blanda.setPlastificado(nueva.getPlastificado());

                } else if (actual instanceof TapaDura dura
                        && propuesta instanceof TapaDura nueva) {

                    dura.setTipo(nueva.getTipo());
                    dura.setCubierta(nueva.getCubierta());
                }

                actualizarPrincipal(con, actual);
                guardarSubtipo(con, actual, true);

                return null;
            });

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "Error al actualizar el libro", e);
        }
    }

    @Override
    public void eliminar(String codigo) {

        validarCodigo(codigo);

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {

            ps.setString(1, codigo);

            comprobarFila(ps.executeUpdate());

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "Error al eliminar el libro", e);
        }
    }

    static Optional<Libro> buscar(Connection con, String codigo)
            throws SQLException {

        try (PreparedStatement ps =
                     con.prepareStatement(SELECT_BY_CODIGO)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? Optional.of(LibroMapper.mapear(rs))
                        : Optional.empty();
            }
        }
    }

    static Libro buscarBloqueado(Connection con, String codigo)
            throws SQLException {

        validarCodigo(codigo);

        try (PreparedStatement ps =
                     con.prepareStatement(BLOQUEAR_LIBRO)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new IllegalStateException(
                            "No existe el libro " + codigo);
                }
            }
        }

        return buscar(con, codigo).orElseThrow(
                () -> new IllegalStateException(
                        "No existe el libro " + codigo));
    }

    private static void insertarPrincipal(Connection con, Libro libro)
            throws SQLException {

        try (PreparedStatement ps =
                     con.prepareStatement(INSERT_LIBRO)) {

            ps.setString(1, libro.getCodigo());
            ps.setString(2, libro.getNombre());
            ps.setString(3, libro.getAutor());
            ps.setString(4, libro.getEditorial());
            ps.setInt(5, libro.getStock());
            ps.setString(6, libro.getEstado().name());

            ps.setString(7,
                    libro instanceof TapaBlanda
                            ? "TAPA_BLANDA" : "TAPA_DURA");

            asignarCliente(ps, 8, libro);

            comprobarFila(ps.executeUpdate());
        }
    }

    private static void actualizarPrincipal(
            Connection con, Libro libro) throws SQLException {

        try (PreparedStatement ps =
                     con.prepareStatement(UPDATE_LIBRO)) {

            ps.setString(1, libro.getNombre());
            ps.setString(2, libro.getAutor());
            ps.setString(3, libro.getEditorial());
            ps.setInt(4, libro.getStock());
            ps.setString(5, libro.getEstado().name());

            asignarCliente(ps, 6, libro);

            ps.setString(7, libro.getCodigo());

            comprobarFila(ps.executeUpdate());
        }
    }

    private static void guardarSubtipo(
            Connection con, Libro libro, boolean actualizar)
            throws SQLException {

        String sql;
        String tipo;
        String atributo;

        if (libro instanceof TapaBlanda blanda) {

            sql = actualizar ? UPDATE_BLANDA : INSERT_BLANDA;

            tipo = blanda.getTipo();
            atributo = blanda.getPlastificado();

        } else if (libro instanceof TapaDura dura) {

            sql = actualizar ? UPDATE_DURA : INSERT_DURA;

            tipo = dura.getTipo();
            atributo = dura.getCubierta();

        } else {

            throw new IllegalArgumentException(
                    "El formato del libro no es válido.");
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            if (actualizar) {

                ps.setString(1, tipo);
                ps.setString(2, atributo);
                ps.setString(3, libro.getCodigo());

            } else {

                ps.setString(1, libro.getCodigo());
                ps.setString(2, tipo);
                ps.setString(3, atributo);
            }

            comprobarFila(ps.executeUpdate());
        }
    }

    private static void asignarCliente(
            PreparedStatement ps, int indice, Libro libro)
            throws SQLException {

        String rut = rutCliente(libro);

        if (rut == null) {
            ps.setNull(indice, Types.VARCHAR);

        } else {
            ps.setString(indice, rut);
        }
    }

    private static String rutCliente(Libro libro) {

        Cliente cliente = libro.getCliente();

        return cliente == null ? null : cliente.getRut();
    }

    private static boolean mismosDatos(Libro a, Libro b) {

        if (a.getClass() != b.getClass()
                || !a.getCodigo().equals(b.getCodigo())
                || !a.getNombre().equals(b.getNombre())
                || !a.getAutor().equals(b.getAutor())
                || !a.getEditorial().equals(b.getEditorial())
                || a.getStock() != b.getStock()
                || a.getEstado() != b.getEstado()
                || !Objects.equals(rutCliente(a), rutCliente(b))) {

            return false;
        }

        if (a instanceof TapaBlanda blandaA
                && b instanceof TapaBlanda blandaB) {

            return blandaA.getTipo().equals(blandaB.getTipo())
                    && blandaA.getPlastificado()
                    .equals(blandaB.getPlastificado());
        }

        if (a instanceof TapaDura duraA
                && b instanceof TapaDura duraB) {

            return duraA.getTipo().equals(duraB.getTipo())
                    && duraA.getCubierta().equals(duraB.getCubierta());
        }

        return false;
    }

    private static void comprobarFila(int filas) {

        if (filas != 1) {

            throw new PersistenciaException(
                    "La operación no afectó exactamente un registro.");
        }
    }

    private static void validarCodigo(String codigo) {

        if (codigo == null || !codigo.matches("[A-Z]{3}[0-9]{3}")) {

            throw new IllegalArgumentException(
                    "El código del libro no es válido.");
        }
    }

    private static void validarLibro(Libro libro) {

        if (!(libro instanceof TapaBlanda)
                && !(libro instanceof TapaDura)) {

            throw new IllegalArgumentException(
                    "Debe indicar un libro con un formato válido.");
        }
    }
}
