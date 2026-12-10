package org.duocexam.thereaderexam.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CatalogoLibros {

    // Constante de la variante obligatoria R2

    public static final int MAXIMO_LIBROS_POR_CLIENTE = 5;

    // Colección tipada de gestión temporal

    private final Map<String, Libro> libros;

    // Constructores

    public CatalogoLibros() {

        this(List.of());
    }

    public CatalogoLibros(Collection<? extends Libro> librosIniciales) {

        if (librosIniciales == null) {

            throw new IllegalArgumentException(
                    "La colección de libros no puede ser nula.");
        }

        this.libros = new LinkedHashMap<>();

        for (Libro libro : librosIniciales) {

            agregar(libro);
        }
    }

    // Operaciones de gestión

    public void agregar(Libro libro) {

        validarLibro(libro);

        if (libros.containsKey(libro.getCodigo())) {

            throw new IllegalArgumentException(
                    "Ya existe un libro registrado con el código "
                            + libro.getCodigo() + ".");
        }

        validarAsociacion(
                libro.getCliente(),
                libro.getCodigo()
        );

        libros.put(libro.getCodigo(), libro);
    }

    public void actualizar(Libro libro) {

        validarLibro(libro);

        buscar(libro.getCodigo());

        validarAsociacion(
                libro.getCliente(),
                libro.getCodigo()
        );

        libros.replace(libro.getCodigo(), libro);
    }

    public Libro eliminar(String codigo) {

        Libro libro = buscar(codigo);

        libros.remove(codigo);

        return libro;
    }

    public Libro buscar(String codigo) {

        if (codigo == null || codigo.isBlank()) {

            throw new IllegalArgumentException(
                    "Debe ingresar el código del libro.");
        }

        Libro libro = libros.get(codigo);

        if (libro == null) {

            throw new IllegalArgumentException(
                    "No existe un libro con el código "
                            + codigo + ".");
        }

        return libro;
    }

    // Consulta de la colección

    public List<Libro> listar() {

        return List.copyOf(libros.values());
    }

    public int contarLibros() {

        return libros.size();
    }

    public int contarLibrosAsociados(Cliente cliente) {

        validarCliente(cliente);

        return contarAsociaciones(cliente, null);
    }

    // Asociación de clientes

    public void asociarCliente(String codigo, Cliente cliente) {

        Libro libro = buscar(codigo);

        validarAsociacion(cliente, codigo);

        libro.setCliente(cliente);
    }

    // Gestión de ventas

    public Venta registrarVenta(String codigo,
                                Cliente cliente,
                                int cantidad) {

        validarCliente(cliente);

        Libro libro = buscar(codigo);

        validarAsociacion(cliente, codigo);

        return Venta.registrar(libro, cliente, cantidad);
    }

    // Resumen del inventario mediante polimorfismo

    public long calcularValorInventario() {

        long total = 0;

        for (Libro libro : libros.values()) {

            total += (long) libro.getStock()
                    * libro.calcularCostoVenta();
        }

        return total;
    }

    // Validaciones internas

    private static void validarLibro(Libro libro) {

        if (libro == null) {

            throw new IllegalArgumentException(
                    "El libro no puede ser nulo.");
        }
    }

    private static void validarCliente(Cliente cliente) {

        if (cliente == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente.");
        }
    }

    // Implementación de la variante R2

    private void validarAsociacion(Cliente cliente,
                                   String codigoExcluido) {

        if (cliente == null) {
            return;
        }

        int cantidadAsociada = contarAsociaciones(
                cliente,
                codigoExcluido
        );

        if (cantidadAsociada >= MAXIMO_LIBROS_POR_CLIENTE) {

            throw new IllegalStateException(
                    "El cliente " + cliente.getNombreCompleto()
                            + " (RUT: " + cliente.getRut() + ") "
                            + "ya tiene el máximo de "
                            + MAXIMO_LIBROS_POR_CLIENTE
                            + " libros asociados. "
                            + "No se permite asociar otro libro.");
        }
    }

    private int contarAsociaciones(Cliente cliente,
                                   String codigoExcluido) {

        int cantidad = 0;

        for (Libro libro : libros.values()) {

            if (!libro.getCodigo().equals(codigoExcluido)
                    && cliente.equals(libro.getCliente())) {

                cantidad++;
            }
        }

        return cantidad;
    }
}
