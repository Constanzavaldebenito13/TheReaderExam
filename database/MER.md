# The Reader — Modelo Entidad-Relación

```mermaid
erDiagram
    CLIENTE o|--o{ LIBRO : ultimo_comprador
    LIBRO ||--o| TAPA_BLANDA : especializa
    LIBRO ||--o| TAPA_DURA : especializa
    CLIENTE ||--o{ VENTA : realiza
    LIBRO ||--o{ VENTA : registra

    CLIENTE {
        VARCHAR(10) rut PK
        VARCHAR(150) nombre_completo
        CHAR(9) telefono
    }

    LIBRO {
        CHAR(6) codigo PK
        VARCHAR(200) nombre
        VARCHAR(150) autor
        VARCHAR(150) editorial
        INT stock
        ENUM estado
        ENUM clase_libro
        VARCHAR(10) rut_cliente FK
    }

    TAPA_BLANDA {
        CHAR(6) codigo PK,FK
        ENUM tipo
        ENUM plastificado
    }

    TAPA_DURA {
        CHAR(6) codigo PK,FK
        ENUM tipo
        ENUM cubierta
    }

    VENTA {
        BIGINT id_venta PK
        CHAR(6) codigo_libro FK
        VARCHAR(10) rut_cliente FK
        INT cantidad
        INT precio_unitario
        DATETIME fecha
    }
```

## Restricciones del modelo

- Esquema normalizado en tercera forma normal (3FN).
- El RUT es unico, inmutable, normalizado y validado mediante modulo 11.
- El telefono contiene exactamente nueve digitos.
- El codigo del libro es unico e inmutable, con tres letras mayusculas y tres digitos.
- Cada libro pertenece exclusivamente a una especializacion.
- El libro y su especializacion se registran mediante una misma transaccion.
- El stock general admite valores entre 0 y 10000 unidades.
- Se conservan los limites especializados de 2000 unidades para tapa blanda y 1000 para tapa dura.
- DISPONIBLE requiere stock positivo y ausencia de cliente asociado.
- VENDIDO requiere stock positivo y cliente asociado.
- AGOTADO requiere stock cero.
- La reposicion de un libro agotado permite volver a DISPONIBLE y elimina la asociacion al ultimo comprador.
- La reposicion no elimina ni modifica ventas historicas.

## Precios de venta

| Formato | Tipo | Precio |
|---|---|---:|
| Tapa blanda | Bolsillo | $5.500 |
| Tapa blanda | Clasico | $11.500 |
| Tapa dura | Clasico | $9.000 |
| Tapa dura | Edicion especial | $18.000 |

Los descuentos y recargos son automaticos segun el tipo.
El precio actual se calcula mediante el modelo Java.
El precio unitario de cada venta se almacena como valor historico.

## Variante obligatoria R2

Un cliente puede comprar como maximo cinco unidades acumuladas,
independientemente del codigo del libro o del numero de compras.

El acumulado se obtiene mediante SUM(cantidad) sobre la tabla venta,
utilizando el RUT del cliente.

Una compra que supere el limite se rechaza con un mensaje explicativo.

Cada compra valida genera un registro independiente, incluso si
corresponde al mismo cliente y al mismo libro.

## Integridad de las ventas

La venta valida el cliente, el limite R2, el stock y el precio.

El registro de la venta y la actualizacion del inventario son atomicos.

Los registros historicos de ventas no pueden modificarse ni eliminarse
mediante las operaciones ordinarias de la aplicacion.

Las referencias historicas utilizan RESTRICT.
Eliminar un libro sin ventas elimina su especializacion mediante CASCADE.
