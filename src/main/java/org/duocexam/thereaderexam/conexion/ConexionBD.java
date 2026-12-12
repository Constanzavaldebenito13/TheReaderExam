package org.duocexam.thereaderexam.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {

    private static final String URL_PREDETERMINADA =
            "jdbc:mysql://localhost:3306/the_reader?sslMode=REQUIRED";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {

        String url = System.getenv("THE_READER_DB_URL");
        String usuario = System.getenv("THE_READER_DB_USER");
        String clave = System.getenv("THE_READER_DB_PASSWORD");

        if (url == null || url.isBlank()) {
            url = URL_PREDETERMINADA;
        }

        if (usuario == null || usuario.isBlank()
                || clave == null || clave.isEmpty()) {

            throw new SQLException(
                    "Las credenciales de MySQL no están configuradas.");
        }

        return DriverManager.getConnection(url, usuario, clave);
    }

    public static void cerrarConexion(Connection conexion)
            throws SQLException {

        if (conexion != null) {
            conexion.close();
        }
    }

    @FunctionalInterface
    public interface Operacion<T> {

        T ejecutar(Connection conexion) throws SQLException;
    }

    public static <T> T enTransaccion(Operacion<T> operacion)
            throws SQLException {

        try (Connection conexion = getConnection()) {

            conexion.setTransactionIsolation(
                    Connection.TRANSACTION_READ_COMMITTED);

            conexion.setAutoCommit(false);

            try {

                T resultado = operacion.ejecutar(conexion);

                conexion.commit();

                return resultado;

            } catch (SQLException | RuntimeException e) {

                try {
                    conexion.rollback();

                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }

                throw e;
            }
        }
    }
}
