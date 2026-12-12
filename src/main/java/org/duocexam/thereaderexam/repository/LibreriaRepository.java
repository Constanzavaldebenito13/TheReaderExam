package org.duocexam.thereaderexam.repository;

import org.duocexam.thereaderexam.dao.ClienteDao;
import org.duocexam.thereaderexam.dao.LibroDao;
import org.duocexam.thereaderexam.dao.VentaDao;
import org.duocexam.thereaderexam.model.CatalogoLibros;
import org.duocexam.thereaderexam.model.Cliente;
import org.duocexam.thereaderexam.model.Libro;
import org.duocexam.thereaderexam.model.Venta;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class LibreriaRepository {

    private final LibroDao libroDao;
    private final ClienteDao clienteDao;
    private final VentaDao ventaDao;

    public LibreriaRepository(LibroDao libroDao,
                              ClienteDao clienteDao,
                              VentaDao ventaDao) {

        this.libroDao = Objects.requireNonNull(libroDao);
        this.clienteDao = Objects.requireNonNull(clienteDao);
        this.ventaDao = Objects.requireNonNull(ventaDao);
    }

    public List<Libro> obtenerLibros() {

        CatalogoLibros catalogo =
                new CatalogoLibros(libroDao.obtenerTodos());

        return catalogo.listar();
    }

    public Optional<Libro> buscarLibro(String codigo) {
        return libroDao.buscarPorCodigo(codigo);
    }

    public void agregarLibro(Libro libro) {

        if (libro == null) {

            throw new IllegalArgumentException(
                    "Debe indicar el libro que desea registrar.");
        }

        libroDao.insertar(libro.copiar());
    }

    public void editarLibro(Libro original, Libro cambios) {

        if (original == null || cambios == null) {

            throw new IllegalArgumentException(
                    "Debe indicar el libro y los cambios.");
        }

        libroDao.actualizar(original.copiar(), cambios.copiar());
    }

    public void eliminarLibro(String codigo) {
        libroDao.eliminar(codigo);
    }

    public List<Cliente> obtenerClientes() {
        return clienteDao.obtenerTodos();
    }

    public Optional<Cliente> buscarCliente(String rut) {
        return clienteDao.buscarPorRut(rut);
    }

    public void agregarCliente(Cliente cliente) {
        clienteDao.insertar(cliente);
    }

    public void actualizarCliente(Cliente cliente) {
        clienteDao.actualizar(cliente);
    }

    public void eliminarCliente(String rut) {
        clienteDao.eliminar(rut);
    }

    public Venta registrarVenta(String codigo,
                                Cliente cliente,
                                int cantidad) {

        return ventaDao.registrar(codigo, cliente, cantidad);
    }

    public long contarUnidadesCompradas(String rut) {
        return ventaDao.contarUnidadesCompradas(rut);
    }

    public List<Venta> obtenerVentas() {
        return ventaDao.obtenerTodos();
    }

    public long calcularValorInventario(List<Libro> libros) {

        CatalogoLibros catalogo = new CatalogoLibros(libros);

        return catalogo.calcularValorInventario();
    }
}
