package org.duocexam.thereaderexam.dao;

import org.duocexam.thereaderexam.conexion.ConexionBD;
import org.duocexam.thereaderexam.model.Cliente;
import org.duocexam.thereaderexam.model.Libro;
import org.duocexam.thereaderexam.model.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MySQLVentaDAO implements VentaDao {

    private static final String TOTAL_COMPRADO =
            "SELECT COALESCE(SUM(cantidad), 0) "
                    + "FROM venta WHERE rut_cliente = ?";

    private static final String INSERT =
            "INSERT INTO venta "
                    + "(codigo_libro, rut_cliente, cantidad, "
                    + "precio_unitario, fecha) VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_ALL =
            "SELECT v.id_venta, v.cantidad, v.precio_unitario, v.fecha, "
                    + "comprador.rut AS comprador_rut, "
                    + "comprador.nombre_completo AS comprador_nombre_completo, "
                    + "comprador.telefono AS comprador_telefono, "
                    + LibroMapper.COLUMNAS
                    + " FROM venta v"
                    + " INNER JOIN libro l ON l.codigo = v.codigo_libro"
                    + " INNER JOIN cliente comprador "
                    + "ON comprador.rut = v.rut_cliente"
                    + LibroMapper.JOINS
                    + " ORDER BY v.fecha DESC, v.id_venta DESC";

    @Override
    public Venta registrar(String codigo, Cliente cliente, int cantidad) {

        if (codigo == null || !codigo.matches("[A-Z]{3}[0-9]{3}")) {

            throw new IllegalArgumentException(
                    "El código del libro no es válido.");
        }

        if (cliente == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente.");
        }

        Venta.validarLimite(0, cantidad);

        Cliente comprador = cliente.copiar();

        try {

            return ConexionBD.enTransaccion(con -> {

                // Registrar o bloquear al cliente dentro de la transacción.

                MySQLClienteDAO.guardar(con, comprador);

                // Obtener el acumulado persistente de unidades compradas.

                long acumulado = contarUnidades(con, comprador.getRut());

                Venta.validarLimite(acumulado, cantidad);

                // Leer y bloquear el stock actual de MySQL.

                Libro libro = MySQLLibroDAO.buscarBloqueado(con, codigo);

                // Validar la venta sobre una copia independiente.

                Venta venta = Venta.registrar(
                        libro.copiar(), comprador, cantidad, acumulado);

                // El trigger de MySQL actualiza el inventario.
                // No se realiza un segundo descuento desde Java.

                long id = insertar(con, venta);

                return Venta.rehidratar(
                        id,
                        venta.getLibro(),
                        comprador,
                        venta.getCantidad(),
                        venta.getPrecioUnitario(),
                        venta.getFecha()
                );
            });

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "Error al registrar la venta", e);
        }
    }

    @Override
    public long contarUnidadesCompradas(String rut) {

        String normalizado = Cliente.validarRut(rut);

        try (Connection con = ConexionBD.getConnection()) {

            return contarUnidades(con, normalizado);

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "No se pudo consultar el historial del cliente", e);
        }
    }

    @Override
    public List<Venta> obtenerTodos() {

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            List<Venta> ventas = new ArrayList<>();

            while (rs.next()) {

                Libro libro = LibroMapper.mapear(rs);

                Cliente comprador = ClienteMapper.mapear(
                        rs, "comprador_");

                ventas.add(Venta.rehidratar(
                        rs.getLong("id_venta"),
                        libro,
                        comprador,
                        rs.getInt("cantidad"),
                        rs.getInt("precio_unitario"),
                        rs.getObject("fecha", LocalDateTime.class)
                ));
            }

            return ventas;

        } catch (SQLException e) {

            throw PersistenciaException.desdeSQL(
                    "No se pudieron obtener las ventas", e);
        }
    }

    private static long contarUnidades(Connection con, String rut)
            throws SQLException {

        try (PreparedStatement ps =
                     con.prepareStatement(TOTAL_COMPRADO)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {

                    throw new SQLException(
                            "No se pudo obtener el acumulado de compras.");
                }

                return rs.getLong(1);
            }
        }
    }

    private static long insertar(Connection con, Venta venta)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(
                INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, venta.getLibro().getCodigo());
            ps.setString(2, venta.getCliente().getRut());
            ps.setInt(3, venta.getCantidad());
            ps.setInt(4, venta.getPrecioUnitario());
            ps.setObject(5, venta.getFecha());

            if (ps.executeUpdate() != 1) {

                throw new SQLException(
                        "No se pudo guardar el registro de venta.");
            }

            try (ResultSet claves = ps.getGeneratedKeys()) {

                if (!claves.next()) {

                    throw new SQLException(
                            "No se obtuvo el identificador de la venta.");
                }

                return claves.getLong(1);
            }
        }
    }
}