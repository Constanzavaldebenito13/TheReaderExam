package org.duocexam.thereaderexam.model;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono){

    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if(rut==null || rut.trim().isEmpty())
            throw new IllegalArgumentException("El Rut no puede estar vacío.");
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty() || !nombreCompleto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")) {
            throw new IllegalArgumentException("El nombre completo no puede estar vacío y solo debe contener letras.");
        }
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
            if (telefono == null || !telefono.matches("^\\d{9}$")) {
                throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono;
    }
}
