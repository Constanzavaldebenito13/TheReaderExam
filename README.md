# The Reader

Aplicación de escritorio para gestionar el inventario y las ventas de una librería.

## Equipo

- Martín Emilio Valenzuela Vidal.
- Constanza Catalina Valdebenito Reyes.

DSY1102 - Desarrollo Orientado a Objetos.
Sección 007D - Grupo 06.

## Tecnologías

- Java 21.
- JavaFX 21.0.6.
- Maven.
- MySQL 8.4.
- MySQL Connector/J 8.4.0.
- JDBC.
- Git y GitHub.

## Funcionalidades

- Registro, consulta, edición y eliminación de libros.
- Gestión de libros de tapa blanda y tapa dura.
- Control de stock y estados.
- Registro y actualización de clientes.
- Registro persistente de ventas.
- Cálculo automático de precios.
- Búsqueda y filtros dinámicos.
- Resumen y valorización del inventario.
- Validación de datos y manejo de excepciones.

## Precios

| Formato | Tipo | Precio |
|---|---|---:|
| Tapa blanda | Bolsillo | $5.500 |
| Tapa blanda | Clásico | $11.500 |
| Tapa dura | Clásico | $9.000 |
| Tapa dura | Edición especial | $18.000 |

Los descuentos y recargos son automáticos según el tipo de libro.

## Reglas de negocio

- Código único de tres letras mayúsculas y tres dígitos.
- RUT normalizado y validado mediante módulo 11.
- Teléfono de nueve dígitos.
- Stock máximo de 2000 unidades para tapa blanda.
- Stock máximo de 1000 unidades para tapa dura.
- No se permiten ventas superiores al stock disponible.
- Las ventas históricas no pueden modificarse ni eliminarse
  mediante las operaciones ordinarias de la aplicación.
- Los libros con ventas registradas no pueden eliminarse.

### Variante R2

Cada cliente puede adquirir un máximo acumulado de cinco unidades,
independientemente del título o del número de compras realizadas.

El límite se calcula mediante el historial persistente de ventas.

Las ventas rechazadas no modifican el inventario ni los datos
del cliente.

### Variante I2

Las filas completas de la tabla se distinguen según el estado:

- Verde: disponible.
- Naranjo: vendido.
- Rojo: agotado.

## Arquitectura

El proyecto utiliza programación orientada a objetos,
MVC y el patrón DAO/Repository.

- model: entidades, interfaces, herencia, polimorfismo y reglas.
- controller: gestión de eventos y comunicación con Repository.
- repository: centralización de las operaciones.
- dao: contratos, implementaciones JDBC y mapeo de resultados.
- conexion: configuración, conexiones y transacciones.
- resources: vistas FXML.

MySQL constituye el almacenamiento persistente del sistema.
Las colecciones Java se utilizan para gestionar datos temporales.

## Base de datos

El esquema contiene cinco tablas:

- cliente
- libro
- tapa_blanda
- tapa_dura
- venta

El script de instalación inicial se encuentra en:

database/the_reader.sql

El modelo entidad-relación se encuentra en:

database/MER.md

Las ventas utilizan transacciones y controles de concurrencia.
MySQL actualiza el inventario automáticamente al registrar una venta.

## Instalación

Clonar el repositorio:

    git clone https://github.com/Constanzavaldebenito13/TheReaderExam.git
    cd TheReaderExam

Instalar Java 21 y MySQL 8.4.

Ejecutar database/the_reader.sql con un usuario administrador
de MySQL sobre una instalación nueva.

El script no corresponde a una migración de bases existentes.

Crear un usuario de aplicación con contraseña propia.
Desde MySQL, reemplazar CAMBIAR_POR_CLAVE_PROPIA por una contraseña segura:

    CREATE USER 'the_reader_app'@'localhost'
    IDENTIFIED BY 'CAMBIAR_POR_CLAVE_PROPIA';

    GRANT SELECT, INSERT, UPDATE, DELETE
    ON the_reader.cliente TO 'the_reader_app'@'localhost';

    GRANT SELECT, INSERT, UPDATE, DELETE
    ON the_reader.libro TO 'the_reader_app'@'localhost';

    GRANT SELECT, INSERT, UPDATE
    ON the_reader.tapa_blanda TO 'the_reader_app'@'localhost';

    GRANT SELECT, INSERT, UPDATE
    ON the_reader.tapa_dura TO 'the_reader_app'@'localhost';

    GRANT SELECT, INSERT
    ON the_reader.venta TO 'the_reader_app'@'localhost';

## Configuración y ejecución en Windows

Desde PowerShell, en la raíz del proyecto:

    $env:THE_READER_DB_URL = "jdbc:mysql://localhost:3306/the_reader?sslMode=REQUIRED"
    $env:THE_READER_DB_USER = "the_reader_app"
    $clave = Read-Host "Contraseña MySQL" -AsSecureString
    $env:THE_READER_DB_PASSWORD = [System.Net.NetworkCredential]::new("", $clave).Password

Compilar y ejecutar:

    .\mvnw.cmd clean javafx:run

Las variables de entorno deben configurarse en la misma sesión
desde la cual se ejecuta la aplicación.

No deben almacenarse credenciales reales en el repositorio.

## Pruebas de regresión

Los programas de prueba del directorio tests permiten comprobar
el modelo y la integración JDBC.

Compilar primero el proyecto:

    .\mvnw.cmd clean compile

Ejecutar las pruebas del modelo:

    javac -encoding UTF-8 --release 21 -cp target/classes -d target/tests tests/RegresionModelo.java
    java -cp "target/tests;target/classes" RegresionModelo

Para las pruebas JDBC se requiere una base de datos aislada y vacía,
instalada con el esquema definitivo y configurada mediante las
variables de entorno de conexión.

No ejecutar las pruebas JDBC sobre una base con datos reales.

Las pruebas abarcan validaciones, precios, inventario, R2,
persistencia, atomicidad, concurrencia y protección del historial.

## Control de versiones

El proyecto conserva el historial de desarrollo y la participación
de ambos integrantes mediante Git.
