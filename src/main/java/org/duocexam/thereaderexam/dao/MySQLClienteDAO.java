package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.conexion.ConexionBD;
import org.duocexam.thereaderexam.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MySQLClienteDAO implements ClienteDao {

    private static final String SELECT_ALL =
            "SELECT rut, nombre_completo, telefono "
                    + "FROM cliente ORDER BY nombre_completo";

    private static final String SELECT_BY_RUT =
            "SELECT rut, nombre_completo, telefono "
                    + "FROM cliente WHERE rut = ?";

    private static final String INSERT =
            "INSERT INTO cliente "
                    + "(rut, nombre_completo, telefono) VALUES (?, ?, ?)";

    private static final String UPDATE =
            "UPDATE cliente SET nombre_completo = ?, "
                    + "telefono = ? WHERE rut = ?";

    private static final String DELETE =
            "DELETE FROM cliente WHERE rut = ?";

    private static final String UPSERT =
            "INSERT INTO cliente "
                    + "(rut, nombre_completo, telefono) VALUES (?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE "
                    + "nombre_completo = ?, telefono = ?";

    @Override
    public List<Cliente> obtenerTodos() {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            List<Cliente> clientes = new ArrayList<>();

            while (rs.next()) {
                clientes.add(ClienteMapper.mapear(rs));
            }

            return clientes;

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "No se pudieron obtener los clientes", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) {

        String normalizado = Cliente.validarRut(rut);

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_RUT)) {

            ps.setString(1, normalizado);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next()
                        ? Optional.of(ClienteMapper.mapear(rs))
                        : Optional.empty();
            }

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "No se pudo buscar el cliente", e);
        }
    }

    @Override
    public boolean existe(String rut) {
        return buscarPorRut(rut).isPresent();
    }

    @Override
    public void insertar(Cliente cliente) {

        validarCliente(cliente);

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());

            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException(
                        "No se pudo insertar el cliente.");
            }

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "Error al insertar el cliente", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) {

        validarCliente(cliente);

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE)) {

            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());

            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException(
                        "No se pudo actualizar el cliente.");
            }

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "Error al actualizar el cliente", e);
        }
    }

    @Override
    public void eliminar(String rut) {

        String normalizado = Cliente.validarRut(rut);

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE)) {

            ps.setString(1, normalizado);

            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException(
                        "No existe el cliente " + normalizado);
            }

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "Error al eliminar el cliente", e);
        }
    }

    static void guardar(Connection con, Cliente cliente)
            throws SQLException {

        validarCliente(cliente);

        try (PreparedStatement ps = con.prepareStatement(UPSERT)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getNombreCompleto());
            ps.setString(5, cliente.getTelefono());

            int filas = ps.executeUpdate();

            if (filas < 0 || filas > 2) {
                throw new SQLException(
                        "Resultado inesperado al guardar el cliente.");
            }
        }
    }

    private static void validarCliente(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }
    }
}