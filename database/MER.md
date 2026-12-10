# The Reader — Modelo Entidad-Relación

```mermaid
erDiagram

    CLIENTE o|--o{ LIBRO : asociado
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

- Esquema normalizado hasta tercera forma normal (3FN).
- Especialización de Libro total y excluyente.
- R2: máximo cinco libros asociados por cliente.
- La asociación de un libro con un cliente es opcional.
- Código de libro único: tres letras mayúsculas y tres dígitos.
- Estados: DISPONIBLE, VENDIDO y AGOTADO.
- Stock general entre 0 y 10000 unidades.
- Límites especializados: 2000 para tapa blanda y 1000 para tapa dura.
- El teléfono contiene nueve dígitos.
- La cantidad y el precio unitario de una venta son positivos.
- El precio histórico de venta se conserva.
- Los precios actuales, descuentos y totales se calculan.
- Las ventas históricas protegen sus referencias mediante RESTRICT.
- La eliminación de un libro sin ventas utiliza CASCADE sobre su especialización.
