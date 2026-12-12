package org.duocexam.thereaderexam.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CatalogoLibros {

    private final Map<String, Libro> libros;

    public CatalogoLibros() {
        this(List.of());
    }

    public CatalogoLibros(Collection<? extends Libro> librosIniciales) {

        if (librosIniciales == null) {
            throw new IllegalArgumentException(
                    "La colección de libros no puede ser nula.");
        }

        libros = new LinkedHashMap<>();

        for (Libro libro : librosIniciales) {
            agregar(libro);
        }
    }

    public void agregar(Libro libro) {

        if (libro == null) {
            throw new IllegalArgumentException(
                    "El libro no puede ser nulo.");
        }

        if (libros.containsKey(libro.getCodigo())) {
            throw new IllegalArgumentException(
                    "Ya existe un libro con el código "
                            + libro.getCodigo() + ".");
        }

        libros.put(libro.getCodigo(), libro.copiar());
    }

    public Libro buscar(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "Debe ingresar el código del libro.");
        }

        Libro libro = libros.get(codigo);

        if (libro == null) {
            throw new IllegalArgumentException(
                    "No existe un libro con el código " + codigo + ".");
        }

        return libro.copiar();
    }

    public Libro eliminar(String codigo) {

        Libro libro = buscar(codigo);

        libros.remove(codigo);

        return libro;
    }

    public List<Libro> listar() {

        return libros.values()
                .stream()
                .map(Libro::copiar)
                .toList();
    }

    public int contarLibros() {
        return libros.size();
    }

    public long calcularValorInventario() {

        long total = 0;

        for (Libro libro : libros.values()) {
            total += (long) libro.getStock()
                    * libro.calcularCostoVenta();
        }

        return total;
    }
}
