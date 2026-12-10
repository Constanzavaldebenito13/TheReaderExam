package org.duocexam.thereaderexam.model;

import java.util.Locale;

public class Cliente {

    // Atributos

    private final String rut;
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

        String normalizado = rut.strip()
                .toUpperCase(Locale.ROOT);

        if (!normalizado.matches(
                "(?:[0-9]{1,8}|[0-9]{1,2}(?:\\.[0-9]{3}){2})-?[0-9K]")) {

            throw new IllegalArgumentException(
                    "El formato del RUT no es válido.");
        }

        String limpio = normalizado
                .replace(".", "")
                .replace("-", "");

        String numero = limpio.substring(0, limpio.length() - 1);
        char digitoVerificador = limpio.charAt(limpio.length() - 1);

        return Integer.parseInt(numero) + "-" + digitoVerificador;
    }

    private static String validarNombreCompleto(
            String nombreCompleto) {

        if (nombreCompleto == null
                || nombreCompleto.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre completo no puede estar vacío.");
        }

        String normalizado = nombreCompleto.strip();

        if (!normalizado.matches("[\\p{L} ]+")) {

            throw new IllegalArgumentException(
                    "El nombre completo solo debe contener letras.");
        }

        return normalizado;
    }

    private static String validarTelefono(String telefono) {

        if (telefono == null
                || !telefono.matches("[0-9]{9}")) {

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

    // Identidad del cliente

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Cliente otro)) {
            return false;
        }

        return rut.equals(otro.rut);
    }

    @Override
    public int hashCode() {
        return rut.hashCode();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}