import org.duocexam.thereaderexam.model.*;
import org.duocexam.thereaderexam.dao.*;
import org.duocexam.thereaderexam.repository.*;
import java.util.concurrent.*;

public class PruebaParche11 {

    private static int aprobadas = 0;

    private static LibreriaRepository repo() {
        return new LibreriaRepository(
            new MySQLLibroDAO(),
            new MySQLClienteDAO(),
            new MySQLVentaDAO()
        );
    }

    private static void comprobar(boolean condicion, String nombre) {
        if (!condicion) {
            throw new AssertionError("[FALLO] " + nombre);
        }
        aprobadas++;
        System.out.println("[OK] " + nombre);
    }

    private static void rechazar(
            Runnable operacion, String motivo, String nombre) {

        boolean rechazado = false;

        try {
            operacion.run();
        } catch (IllegalArgumentException |
                 IllegalStateException |
                 PersistenciaException e) {

            if (!e.getMessage().contains(motivo)) {
                throw new AssertionError(
                    "[FALLO] Motivo inesperado: " + e.getMessage(), e);
            }

            rechazado = true;
        }

        comprobar(rechazado, nombre);
    }

    private static Libro blanda(String codigo, int stock) {
        return new TapaBlanda(
            codigo, "Fahrenheit 451", "Ray Bradbury",
            "Editorial Prueba", stock,
            EstadoLibro.DISPONIBLE, "BOLSILLO", "MATE"
        );
    }

    private static Libro dura(String codigo, int stock) {
        return new TapaDura(
            codigo, "1984", "George Orwell",
            "Editorial Prueba", stock,
            EstadoLibro.DISPONIBLE, "CLASICO", "SI"
        );
    }

    private static Cliente cliente(String rut, String nombre) {
        return new Cliente(rut, nombre, "912345678");
    }

    private static Libro buscar(LibreriaRepository r, String codigo) {
        return r.buscarLibro(codigo).orElseThrow();
    }

    private static boolean intentarVenta(
            CyclicBarrier barrera, String codigo,
            Cliente cliente, int cantidad, String motivo)
            throws Exception {

        barrera.await(10, TimeUnit.SECONDS);

        try {
            repo().registrarVenta(codigo, cliente, cantidad);
            return true;
        } catch (IllegalStateException | PersistenciaException e) {
            if (!e.getMessage().contains(motivo)) {
                throw e;
            }
            return false;
        }
    }

    public static void main(String[] args) throws Exception {

        LibreriaRepository r = repo();

        if (!r.obtenerLibros().isEmpty()
                || !r.obtenerClientes().isEmpty()
                || !r.obtenerVentas().isEmpty()) {

            throw new IllegalStateException(
                "La base de pruebas debe estar vacia.");
        }

        Cliente a = cliente("12.345.678-5", "Cliente Uno");
        Cliente b = cliente("11111111-1", "Cliente Dos");
        Cliente c = cliente("22222222-2", "Cliente Tres");
        Cliente d = cliente("33333333-3", "Cliente Cuatro");
        Cliente e = cliente("44444444-4", "Cliente Cinco");
        Cliente f = cliente("55555555-5", "Cliente Seis");
        Cliente g = cliente("66666666-6", "Cliente Siete");

        comprobar(a.getRut().equals("12345678-5"),
            "Normalizacion del RUT");

        rechazar(
            () -> cliente("12345678-9", "Cliente Invalido"),
            "verificador", "RUT invalido");

        r.agregarLibro(blanda("ZZP101", 7));
        r.agregarLibro(dura("ZZP102", 4));
        r.agregarLibro(blanda("ZZP103", 4));
        r.agregarLibro(blanda("ZZP104", 4));
        r.agregarLibro(dura("ZZP105", 1));

        comprobar(r.obtenerLibros().size() == 5,
            "Insercion y reconstruccion polimorfica");

        comprobar(
            buscar(r, "ZZP101").calcularCostoVenta() == 5500
            && buscar(r, "ZZP102").calcularCostoVenta() == 9000,
            "Precios persistentes");

        rechazar(
            () -> r.agregarLibro(blanda("ZZP101", 7)),
            "ya existe", "Codigo duplicado");

        rechazar(
            () -> r.registrarVenta("ZZP101", a, 6),
            "5 libros", "Rechaza seis unidades");

        comprobar(r.buscarCliente(a.getRut()).isEmpty(),
            "Compra rechazada no registra cliente");

        Venta primera = r.registrarVenta("ZZP101", a, 3);

        comprobar(
            primera.getId() != null
            && primera.calcularTotal() == 16500,
            "Venta persistida con ID y total correcto");

        r.registrarVenta("ZZP101", a, 2);

        comprobar(
            r.contarUnidadesCompradas(a.getRut()) == 5
            && r.obtenerVentas().size() == 2
            && buscar(r, "ZZP101").getStock() == 2,
            "Compras repetidas y descuento unico de stock");

        rechazar(
            () -> r.registrarVenta("ZZP101", a, 1),
            "5 libros", "Rechaza sexta unidad del mismo titulo");

        rechazar(
            () -> repo().registrarVenta("ZZP102", a, 1),
            "5 libros", "R2 persistente entre titulos y conexiones");

        Cliente cambioRechazado =
            cliente(a.getRut(), "Nombre Modificado");

        rechazar(
            () -> r.registrarVenta("ZZP102", cambioRechazado, 1),
            "5 libros", "Rechazo de venta con cambio de cliente");

        comprobar(
            r.buscarCliente(a.getRut()).orElseThrow()
                .getNombreCompleto().equals("Cliente Uno"),
            "Rollback de actualizacion del cliente");

        rechazar(
            () -> r.registrarVenta("ZZP102", c, 5),
            "Stock insuficiente", "Venta superior al stock");

        comprobar(
            r.buscarCliente(c.getRut()).isEmpty()
            && buscar(r, "ZZP102").getStock() == 4
            && r.obtenerVentas().size() == 2,
            "Rollback completo de venta fallida");

        r.registrarVenta("ZZP101", b, 2);

        comprobar(
            buscar(r, "ZZP101").getStock() == 0
            && buscar(r, "ZZP101").getEstado() == EstadoLibro.AGOTADO
            && r.contarUnidadesCompradas(a.getRut()) == 5,
            "Agotamiento y conservacion del historial anterior");

        Libro original = buscar(r, "ZZP101");
        TapaBlanda cambios = (TapaBlanda) original.copiar();

        cambios.setStock(10);
        cambios.setTipo("CLASICO");

        r.editarLibro(original, cambios);

        Libro repuesto = buscar(r, "ZZP101");

        comprobar(
            repuesto.getStock() == 10
            && repuesto.getEstado() == EstadoLibro.DISPONIBLE
            && repuesto.getCliente() == null
            && repuesto.calcularCostoVenta() == 11500,
            "Edicion, reposicion y recargo automatico");

        comprobar(
            r.obtenerVentas().stream()
                .filter(v -> v.getLibro().getCodigo().equals("ZZP101"))
                .allMatch(v -> v.getPrecioUnitario() == 5500),
            "Conservacion del precio historico");

        rechazar(
            () -> r.editarLibro(original, cambios),
            "modificado", "Rechaza edicion desactualizada");

        rechazar(
            () -> r.eliminarLibro("ZZP101"),
            "relacionada", "Proteccion de libros con ventas");

        r.agregarLibro(blanda("ZZP106", 2));
        r.eliminarLibro("ZZP106");

        comprobar(r.buscarLibro("ZZP106").isEmpty(),
            "Eliminacion de libro sin ventas");

        r.agregarCliente(g);
        g.setNombreCompleto("Cliente Actualizado");
        r.actualizarCliente(g);

        comprobar(
            r.buscarCliente(g.getRut()).orElseThrow()
                .getNombreCompleto().equals("Cliente Actualizado"),
            "CRUD de clientes");

        r.eliminarCliente(g.getRut());

        comprobar(r.buscarCliente(g.getRut()).isEmpty(),
            "Eliminacion de cliente sin ventas");

        // Dos ventas simultaneas para un mismo cliente.

        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {

            CyclicBarrier barrera = new CyclicBarrier(2);

            Future<Boolean> venta1 = pool.submit(() ->
                intentarVenta(barrera, "ZZP103", d, 3, "5 libros"));

            Future<Boolean> venta2 = pool.submit(() ->
                intentarVenta(barrera, "ZZP104", d, 3, "5 libros"));

            boolean resultado1 = venta1.get(30, TimeUnit.SECONDS);
            boolean resultado2 = venta2.get(30, TimeUnit.SECONDS);

            comprobar(
                resultado1 != resultado2
                && r.contarUnidadesCompradas(d.getRut()) == 3
                && buscar(r, "ZZP103").getStock()
                   + buscar(r, "ZZP104").getStock() == 5,
                "Concurrencia: protege el limite R2");
        }

        // Dos compradores compiten por la ultima unidad.

        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {

            CyclicBarrier barrera = new CyclicBarrier(2);

            Future<Boolean> venta1 = pool.submit(() ->
                intentarVenta(barrera, "ZZP105", e, 1, "Stock insuficiente"));

            Future<Boolean> venta2 = pool.submit(() ->
                intentarVenta(barrera, "ZZP105", f, 1, "Stock insuficiente"));

            boolean resultado1 = venta1.get(30, TimeUnit.SECONDS);
            boolean resultado2 = venta2.get(30, TimeUnit.SECONDS);

            comprobar(
                resultado1 != resultado2
                && buscar(r, "ZZP105").getStock() == 0
                && buscar(r, "ZZP105").getEstado() == EstadoLibro.AGOTADO
                && r.contarUnidadesCompradas(e.getRut())
                   + r.contarUnidadesCompradas(f.getRut()) == 1,
                "Concurrencia: impide sobreventa");
        }

        comprobar(r.obtenerVentas().size() == 5,
            "Historial final de ventas");

        System.out.println();
        System.out.println("TOTAL APROBADAS: " + aprobadas);
    }
}