package org.duocexam.thereaderexam.model;

import java.text.Normalizer;
import java.util.Locale;

public class Cliente {

    private final String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        this.rut = validarRut(rut);
        this.nombreCompleto = validarNombreCompleto(nombreCompleto);
        this.telefono = validarTelefono(telefono);
    }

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

    public static String validarRut(String rut) {

        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException(
                    "El RUT no puede estar vacío.");
        }

        String normalizado = rut.strip().toUpperCase(Locale.ROOT);

        if (!normalizado.matches(
                "(?:[0-9]{1,8}-?[0-9K]"
                        + "|[0-9]{1,3}\\.[0-9]{3}-[0-9K]"
                        + "|[0-9]{1,2}\\.[0-9]{3}\\.[0-9]{3}-[0-9K])")) {

            throw new IllegalArgumentException(
                    "El formato del RUT no es válido.");
        }

        String limpio = normalizado
                .replace(".", "")
                .replace("-", "");

        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char digitoIngresado = limpio.charAt(limpio.length() - 1);

        int numero = Integer.parseInt(cuerpo);

        if (numero <= 0) {
            throw new IllegalArgumentException(
                    "El número del RUT debe ser positivo.");
        }

        int suma = 0;
        int factor = 2;
        int restante = numero;

        while (restante > 0) {
            suma += (restante % 10) * factor;
            restante /= 10;
            factor = factor == 7 ? 2 : factor + 1;
        }

        int resultado = 11 - suma % 11;

        char digitoEsperado = switch (resultado) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> Character.forDigit(resultado, 10);
        };

        if (digitoIngresado != digitoEsperado) {
            throw new IllegalArgumentException(
                    "El dígito verificador del RUT no es válido.");
        }

        return numero + "-" + digitoEsperado;
    }

    private static String validarNombreCompleto(String nombreCompleto) {

        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre completo no puede estar vacío.");
        }

        String normalizado = Normalizer.normalize(
                nombreCompleto.strip(), Normalizer.Form.NFC);

        if (normalizado.codePointCount(0, normalizado.length()) > 150) {
            throw new IllegalArgumentException(
                    "El nombre completo no puede superar los 150 caracteres.");
        }

        if (!normalizado.matches(
                "\\p{L}[\\p{L}\\p{M}]*"
                        + "(?:(?: +|\\. ?|['’\\-])"
                        + "\\p{L}[\\p{L}\\p{M}]*)*\\.?")) {

            throw new IllegalArgumentException(
                    "El nombre completo contiene caracteres no válidos.");
        }

        return normalizado;
    }

    private static String validarTelefono(String telefono) {

        if (telefono == null || !telefono.matches("[0-9]{9}")) {
            throw new IllegalArgumentException(
                    "El teléfono debe contener exactamente 9 dígitos numéricos.");
        }

        return telefono;
    }

    public void actualizarDatos(String nombreCompleto, String telefono) {

        String nombreValidado = validarNombreCompleto(nombreCompleto);
        String telefonoValidado = validarTelefono(telefono);

        this.nombreCompleto = nombreValidado;
        this.telefono = telefonoValidado;
    }

    public Cliente copiar() {
        return new Cliente(rut, nombreCompleto, telefono);
    }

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