import org.duocexam.thereaderexam.model.*;
import java.util.List;

public class RegresionModelo {

    private static int total = 0;

    private static void verificar(boolean correcto, String prueba) {
        if (!correcto) {
            throw new AssertionError("[FALLO] " + prueba);
        }
        total++;
        System.out.println("[OK] " + prueba);
    }

    private static void rechazar(Runnable operacion, String prueba) {
        boolean rechazo = false;
        try {
            operacion.run();
        } catch (IllegalArgumentException | IllegalStateException e) {
            rechazo = true;
        }
        verificar(rechazo, prueba);
    }

    public static void main(String[] args) {

        Cliente cliente = new Cliente(
            "12.345.678-5", "Maria Muller", "912345678");

        TapaBlanda blanda = new TapaBlanda(
            "LIB001", "Fahrenheit 451", "J.K. Rowling", "Planeta",
            10, EstadoLibro.DISPONIBLE, "BOLSILLO", "MATE");

        TapaDura dura = new TapaDura(
            "LIB002", "1984", "George Orwell", "Planeta",
            10, EstadoLibro.DISPONIBLE, "CLASICO", "SI");

        verificar(blanda.calcularCostoVenta() == 5500,
            "Precio tapa blanda bolsillo");

        blanda.setTipo("CLASICO");

        verificar(blanda.calcularCostoVenta() == 11500,
            "Precio tapa blanda clasica");

        verificar(dura.calcularCostoVenta() == 9000,
            "Precio tapa dura clasica");

        dura.setTipo("EDICION ESPECIAL");

        verificar(dura.calcularCostoVenta() == 18000,
            "Precio tapa dura especial");

        verificar(new Cliente("6-k", "Ana Perez-Garcia",
            "912345678").getRut().equals("6-K"), "RUT con K");

        rechazar(() -> new Cliente("0-0", "Cliente Prueba",
            "912345678"), "RUT cero");

        rechazar(() -> cliente.setTelefono("12345678"),
            "Telefono invalido");

        rechazar(() -> cliente.setNombreCompleto("Cliente123"),
            "Nombre de cliente invalido");

        rechazar(() -> cliente.setNombreCompleto("A".repeat(151)),
            "Longitud maxima de cliente");

        blanda.setAutor("M\u00fcller");

        verificar(blanda.getAutor().equals("M\u00fcller"),
            "Caracteres internacionales");

        rechazar(() -> blanda.setNombre("*****"),
            "Titulo invalido");

        rechazar(() -> blanda.setAutor("12345"),
            "Autor invalido");

        rechazar(() -> blanda.setNombre("A".repeat(201)),
            "Longitud maxima de titulo");

        rechazar(() -> blanda.setEditorial("A".repeat(151)),
            "Longitud maxima de editorial");

        rechazar(() -> blanda.setStock(-1),
            "Stock negativo");

        blanda.setStock(2000);

        rechazar(() -> blanda.agregarStock(1),
            "Limite tapa blanda");

        dura.setStock(1000);

        rechazar(() -> dura.agregarStock(1),
            "Limite tapa dura");

        verificar(blanda.getStock() == 2000
            && dura.getStock() == 1000,
            "Stock intacto despues del rechazo");

        rechazar(() -> blanda.agregarStock(Integer.MAX_VALUE),
            "Proteccion contra desbordamiento");

        rechazar(() -> blanda.avanzarEstado(),
            "Impide venta manual sin operacion comercial");

        blanda.setStock(5);

        rechazar(() -> Venta.registrar(blanda, cliente, 0, 0),
            "Venta de cero unidades");

        rechazar(() -> Venta.registrar(blanda, cliente, -1, 0),
            "Venta negativa");

        rechazar(() -> Venta.registrar(blanda, cliente, 3, 3),
            "R2 acumulada en el modelo");

        verificar(blanda.getStock() == 5
            && blanda.getEstado() == EstadoLibro.DISPONIBLE,
            "Venta rechazada no modifica el libro");

        Venta venta = Venta.registrar(blanda, cliente, 5, 0);

        verificar(blanda.getStock() == 0
            && blanda.getEstado() == EstadoLibro.AGOTADO,
            "Agotamiento automatico");

        verificar(venta.calcularTotal() == 57500,
            "Total de venta");

        blanda.agregarStock(10);

        verificar(blanda.getEstado() == EstadoLibro.DISPONIBLE
            && blanda.getCliente() == null,
            "Reposicion correcta");

        cliente.setNombreCompleto("Nombre Modificado");

        verificar(venta.getCliente().getNombreCompleto()
            .equals("Maria Muller"),
            "Copia independiente del cliente historico");

        venta.getLibro().setNombre("Otro titulo");

        verificar(venta.getLibro().getNombre()
            .equals("Fahrenheit 451"),
            "Proteccion del libro historico en memoria");

        CatalogoLibros catalogo =
            new CatalogoLibros(List.of(blanda, dura));

        catalogo.buscar("LIB001").setStock(1);

        verificar(catalogo.buscar("LIB001").getStock() == 10,
            "Encapsulamiento del catalogo");

        rechazar(() -> catalogo.agregar(blanda),
            "Codigo duplicado en catalogo");

        catalogo.eliminar("LIB002");

        verificar(catalogo.contarLibros() == 1,
            "Eliminacion en coleccion tipada");

        verificar(catalogo.calcularValorInventario() == 115000,
            "Valorizacion polimorfica del inventario");

        System.out.println("TOTAL APROBADAS: " + total);
    }
}