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

- Esquema en 3FN: los atributos dependen de la clave de su tabla; los precios actuales, descuentos y totales se calculan, sin almacenarlos redundantemente.
- Libro: especialización total y excluyente. El libro y su subtipo se insertan en una misma transacción.
- RUT y código del libro son inmutables. RUT normalizado sin puntos y con guion; teléfono de nueve dígitos; código de tres letras mayúsculas y tres dígitos.
- Estado: DISPONIBLE, VENDIDO o AGOTADO. Stock de 0 a 10000; límites especializados de 2000 (tapa blanda) y 1000 (tapa dura), conservados del modelo Java.
- DISPONIBLE requiere stock positivo; VENDIDO requiere cliente; AGOTADO requiere stock cero. Se conservan los ajustes de stock y la reposición del modelo Java.
- Tapa blanda: BOLSILLO o CLASICO; plastificado MATE, BRILLANTE o SIN LAMINAR. Tapa dura: CLASICO o EDICION ESPECIAL; cubierta SI o NO.
- R2: máximo cinco libros distintos actualmente asociados al mismo cliente. La asociación es opcional; no se cuentan unidades ni ventas históricas. Una sexta asociación se rechaza con un mensaje explicativo.
- Venta: identificador autoincremental, cantidad y precio unitario positivos; se conserva el precio histórico. La venta y la actualización del inventario forman una sola transacción.
- Las referencias a clientes y las de ventas utilizan RESTRICT; eliminar un libro sin ventas elimina su subtipo mediante CASCADE.
