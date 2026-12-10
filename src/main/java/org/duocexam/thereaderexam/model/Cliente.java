
package org.duocexam.thereaderexam.model;

public class Cliente {

    // Atributos

    private String rut;
    private String nombreCompleto;
    private String telefono;

    // Constructor

    public Cliente(String rut, String nombreCompleto,
                   String telefono) {

        this.rut = validarRut(rut);
        this.nombreCompleto = validarNombreCompleto(nombreCompleto);
        this.telefono = validarTelefono(telefono);
    }

    // Getters y setters

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = validarRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = validarNombreCompleto(nombreCompleto);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = validarTelefono(telefono);
    }

    // Validaciones internas

    private static String validarRut(String rut) {

        if (rut == null || rut.isBlank()) {

            throw new IllegalArgumentException(
                    "El RUT no puede estar vacío.");
        }

        return rut.strip();
    }

    private static String validarNombreCompleto(
            String nombreCompleto) {

        if (nombreCompleto == null
                || nombreCompleto.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre completo no puede estar vacío.");
        }

        String nombreNormalizado = nombreCompleto.strip();

        if (!nombreNormalizado.matches(
                "[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {

            throw new IllegalArgumentException(
                    "El nombre completo solo debe contener letras.");
        }

        return nombreNormalizado;
    }

    private static String validarTelefono(String telefono) {

        if (telefono == null || telefono.isBlank()) {

            throw new IllegalArgumentException(
                    "El teléfono no puede estar vacío.");
        }

        if (!telefono.matches("[0-9]{9}")) {

            throw new IllegalArgumentException(
                    "El teléfono debe contener exactamente "
                            + "9 dígitos numéricos.");
        }

        return telefono;
    }

    // Comportamientos del cliente

    public void actualizarDatos(String nombreCompleto,
                                String telefono) {

        String nombreValidado =
                validarNombreCompleto(nombreCompleto);

        String telefonoValidado =
                validarTelefono(telefono);

        this.nombreCompleto = nombreValidado;
        this.telefono = telefonoValidado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente other)) return false;
        if (this.rut == null || other.rut == null) return false;
        return this.rut.trim().equalsIgnoreCase(other.rut.trim());
    }

    @Override
    public int hashCode() {
        return rut == null ? 0 : rut.trim().toUpperCase().hashCode();
    }



}