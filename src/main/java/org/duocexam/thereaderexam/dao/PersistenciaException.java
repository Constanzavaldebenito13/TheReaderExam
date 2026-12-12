package org.duocexam.thereaderexam.dao;

import java.sql.SQLException;

public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public static PersistenciaException desdeSQL(
            String operacion, SQLException causa) {

        String detalle = switch (causa.getErrorCode()) {

            case 1062 -> "El registro ya existe.";

            case 1451 -> "El registro no puede eliminarse porque "
                    + "tiene información relacionada.";

            case 1452 -> "No existe el registro relacionado.";

            case 1205, 1213 -> "Otra operación está utilizando estos datos. "
                    + "Intente nuevamente.";

            case 1406 -> "Uno de los campos supera la longitud permitida.";

            case 3819 -> "Los datos incumplen una restricción "
                    + "de la base de datos.";

            default -> {

                if ("45000".equals(causa.getSQLState())) {
                    yield causa.getMessage();
                }

                yield "No se pudo completar la operación en MySQL.";
            }
        };

        return new PersistenciaException(
                operacion + ": " + detalle, causa);
    }
}
