The Reader

Aplicación de escritorio para administrar el inventario de una librería. Permite registrar libros, controlar su stock y venderlos a clientes.

## Funcionalidades

- Agregar libros nuevos (tapa blanda o tapa dura).
- Editar los datos de un libro registrado.
- Eliminar libros del inventario.
- Buscar libros y filtrarlos por tipo o por estado.
- Vender libros indicando la cantidad de unidades y los datos del cliente.
- Cambiar el estado de un libro: **disponible**, **vendido** o **agotado**.
- Ver un resumen del inventario: total de libros, disponibles, vendidos, agotados y valor total del inventario.

## Tipos de libro

### Tapa blanda
- Formato: bolsillo o clásico.
- Plastificado: mate, brillante o sin laminar.
- Los libros de bolsillo pueden tener descuento.
- Stock máximo: 2000 unidades.

### Tapa dura
- Formato: clásico o edición especial.
- Puede tener o no sobrecubierta.
- Los libros clásicos pueden tener descuento.
- Stock máximo: 1000 unidades.

## Estados de un libro

| Estado | Significado |
|---|---|
| Disponible | Tiene stock y se puede vender. |
| Vendido | Se registró una venta del libro. |
| Agotado | No tiene stock; no se puede vender. |

## Uso

1. Abre la aplicación: verás la lista de libros y el resumen del inventario.
2. **Agregar:** presiona **Nuevo libro**, completa el formulario y presiona **Guardar**.
3. **Editar o eliminar:** selecciona un libro en la tabla y usa el botón correspondiente.
4. **Vender:** selecciona un libro, elige las unidades y presiona **Vender**. Se te pedirán los datos del cliente.
5. **Buscar:** usa el buscador y los filtros para encontrar libros más rápido.

## Reglas importantes

- El código de cada libro es único y no se puede modificar después de crearlo.
- Un libro sin stock pasa automáticamente a **agotado** y no se puede vender.
- El formato (tapa blanda o tapa dura) no se puede cambiar una vez creado el libro.
- Los descuentos solo se pueden activar en los tipos que los permiten (bolsillo en tapa blanda, clásico en tapa dura).

## Requisitos

- Java 21 o superior
- Maven

## Instalación y ejecución

```bash
git clone <url-del-repositorio>
cd the-reader
mvn clean javafx:run
```

## Tecnologías

- Java 21
- JavaFX
- Maven