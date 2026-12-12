-- The Reader | MySQL 8.4 | Instalacion inicial

CREATE DATABASE IF NOT EXISTS the_reader
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

USE the_reader;

CREATE TABLE cliente (
                         rut VARCHAR(10) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
                         nombre_completo VARCHAR(150) NOT NULL,
                         telefono CHAR(9) NOT NULL,

                         CHECK (REGEXP_LIKE(rut, '^[1-9][0-9]{0,7}-[0-9K]$', 'c')),
                         CHECK (REGEXP_LIKE(nombre_completo, '[[:alpha:]]')),
                         CHECK (NOT REGEXP_LIKE(nombre_completo, '[[:digit:][:cntrl:]]')),
                         CHECK (REGEXP_LIKE(telefono, '^[0-9]{9}$'))
) ENGINE = InnoDB;


CREATE TABLE libro (
                       codigo CHAR(6) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
                       nombre VARCHAR(200) NOT NULL,
                       autor VARCHAR(150) NOT NULL,
                       editorial VARCHAR(150) NOT NULL,
                       stock INT NOT NULL,
                       estado ENUM('DISPONIBLE', 'VENDIDO', 'AGOTADO') NOT NULL,
                       clase_libro ENUM('TAPA_BLANDA', 'TAPA_DURA') NOT NULL,
                       rut_cliente VARCHAR(10) CHARACTER SET ascii COLLATE ascii_bin NULL,

                       CONSTRAINT fk_libro_cliente FOREIGN KEY (rut_cliente)
                           REFERENCES cliente(rut)
                           ON DELETE RESTRICT ON UPDATE RESTRICT,

                       CHECK (REGEXP_LIKE(codigo, '^[A-Z]{3}[0-9]{3}$', 'c')),

                       CHECK (REGEXP_LIKE(nombre, '[[:alnum:]]')),
                       CHECK (REGEXP_LIKE(autor, '[[:alpha:]]')),
                       CHECK (REGEXP_LIKE(editorial, '[[:alpha:]]')),

                       CHECK (NOT REGEXP_LIKE(nombre, '[[:cntrl:]]')),
                       CHECK (NOT REGEXP_LIKE(autor, '[[:cntrl:]]')),
                       CHECK (NOT REGEXP_LIKE(editorial, '[[:cntrl:]]')),

                       CHECK (stock BETWEEN 0 AND 10000),

                       CHECK (
                           (clase_libro = 'TAPA_BLANDA' AND stock <= 2000)
                               OR
                           (clase_libro = 'TAPA_DURA' AND stock <= 1000)
                           ),

                       CHECK (
                           (estado IN ('DISPONIBLE', 'VENDIDO') AND stock > 0)
                               OR
                           (estado = 'AGOTADO' AND stock = 0)
                           )
) ENGINE = InnoDB;


CREATE TABLE tapa_blanda (
                             codigo CHAR(6) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
                             tipo ENUM('BOLSILLO', 'CLASICO') NOT NULL,
                             plastificado ENUM('MATE', 'BRILLANTE', 'SIN LAMINAR') NOT NULL,

                             CONSTRAINT fk_blanda_libro FOREIGN KEY (codigo)
                                 REFERENCES libro(codigo)
                                 ON DELETE CASCADE ON UPDATE RESTRICT,

                             CHECK (tipo IN ('BOLSILLO', 'CLASICO')),
                             CHECK (plastificado IN ('MATE', 'BRILLANTE', 'SIN LAMINAR'))
) ENGINE = InnoDB;


CREATE TABLE tapa_dura (
                           codigo CHAR(6) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
                           tipo ENUM('CLASICO', 'EDICION ESPECIAL') NOT NULL,
                           cubierta ENUM('SI', 'NO') NOT NULL,

                           CONSTRAINT fk_dura_libro FOREIGN KEY (codigo)
                               REFERENCES libro(codigo)
                               ON DELETE CASCADE ON UPDATE RESTRICT,

                           CHECK (tipo IN ('CLASICO', 'EDICION ESPECIAL')),
                           CHECK (cubierta IN ('SI', 'NO'))
) ENGINE = InnoDB;


CREATE TABLE venta (
                       id_venta BIGINT AUTO_INCREMENT PRIMARY KEY,
                       codigo_libro CHAR(6) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
                       rut_cliente VARCHAR(10) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
                       cantidad INT NOT NULL,
                       precio_unitario INT NOT NULL,
                       fecha DATETIME NOT NULL,

                       CONSTRAINT fk_venta_libro FOREIGN KEY (codigo_libro)
                           REFERENCES libro(codigo)
                           ON DELETE RESTRICT ON UPDATE RESTRICT,

                       CONSTRAINT fk_venta_cliente FOREIGN KEY (rut_cliente)
                           REFERENCES cliente(rut)
                           ON DELETE RESTRICT ON UPDATE RESTRICT,

                       CHECK (cantidad BETWEEN 1 AND 5),
                       CHECK (precio_unitario IN (5500, 9000, 11500, 18000))
) ENGINE = InnoDB;


DELIMITER $$

-- Validacion del digito verificador del RUT

CREATE TRIGGER trg_cliente_insertar
    BEFORE INSERT ON cliente
    FOR EACH ROW
BEGIN
    DECLARE v_numero INT;
    DECLARE v_suma INT DEFAULT 0;
    DECLARE v_factor INT DEFAULT 2;
    DECLARE v_resultado INT;
    DECLARE v_digito CHAR(1);

    IF NOT REGEXP_LIKE(
        NEW.rut, '^[1-9][0-9]{0,7}-[0-9K]$', 'c'
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El formato del RUT no es valido.';
END IF;

SET v_numero = CAST(
        SUBSTRING_INDEX(NEW.rut, '-', 1) AS UNSIGNED
    );

    WHILE v_numero > 0 DO
        SET v_suma = v_suma + MOD(v_numero, 10) * v_factor;
        SET v_numero = v_numero DIV 10;
        SET v_factor = IF(v_factor = 7, 2, v_factor + 1);
END WHILE;

    SET v_resultado = 11 - MOD(v_suma, 11);

    SET v_digito = CASE v_resultado
        WHEN 11 THEN '0'
        WHEN 10 THEN 'K'
        ELSE CAST(v_resultado AS CHAR)
END;

    IF BINARY RIGHT(NEW.rut, 1) <> BINARY v_digito THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El digito verificador del RUT no es valido.';
END IF;
END$$


CREATE TRIGGER trg_cliente_actualizar
    BEFORE UPDATE ON cliente
    FOR EACH ROW
BEGIN
    IF NEW.rut <> OLD.rut THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se permite modificar el RUT.';
END IF;
END$$


-- Coherencia del inventario

CREATE TRIGGER trg_libro_insertar
    BEFORE INSERT ON libro
    FOR EACH ROW
BEGIN
    IF NEW.estado = 'VENDIDO' OR NEW.rut_cliente IS NOT NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Un libro nuevo no puede registrar una venta previa.';
END IF;
END$$


CREATE TRIGGER trg_libro_actualizar
    BEFORE UPDATE ON libro
    FOR EACH ROW
BEGIN
    IF NEW.codigo <> OLD.codigo
        OR NEW.clase_libro <> OLD.clase_libro THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El codigo y el formato son inmutables.';
END IF;

IF NEW.estado = 'DISPONIBLE'
        AND NEW.rut_cliente IS NOT NULL THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Un libro disponible no debe tener cliente asociado.';
END IF;

    IF NEW.estado = 'VENDIDO'
        AND NEW.rut_cliente IS NULL THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Un libro vendido debe tener cliente asociado.';
END IF;

    IF NEW.estado <> OLD.estado AND NOT (
        (OLD.estado = 'DISPONIBLE' AND NEW.estado = 'VENDIDO')
        OR
        (OLD.estado = 'DISPONIBLE' AND NEW.estado = 'AGOTADO')
        OR
        (OLD.estado = 'VENDIDO' AND NEW.estado = 'AGOTADO')
        OR
        (OLD.estado = 'AGOTADO' AND NEW.estado = 'DISPONIBLE')
    ) THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Transicion de estado no permitida.';
END IF;

    IF NEW.rut_cliente IS NOT NULL
        AND NOT EXISTS (
            SELECT 1
            FROM venta
            WHERE codigo_libro = NEW.codigo
              AND rut_cliente = NEW.rut_cliente
        ) THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La asociacion requiere una venta registrada.';
END IF;
END$$


-- Integridad de las especializaciones

CREATE TRIGGER trg_blanda_insertar
    BEFORE INSERT ON tapa_blanda
    FOR EACH ROW
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM libro
        WHERE codigo = NEW.codigo
          AND clase_libro = 'TAPA_BLANDA'
    ) THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Especializacion de tapa blanda incorrecta.';
END IF;
END$$


CREATE TRIGGER trg_dura_insertar
    BEFORE INSERT ON tapa_dura
    FOR EACH ROW
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM libro
        WHERE codigo = NEW.codigo
          AND clase_libro = 'TAPA_DURA'
    ) THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Especializacion de tapa dura incorrecta.';
END IF;
END$$


CREATE TRIGGER trg_blanda_actualizar
    BEFORE UPDATE ON tapa_blanda
    FOR EACH ROW
BEGIN
    IF NEW.codigo <> OLD.codigo THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se permite modificar el codigo.';
END IF;
END$$


CREATE TRIGGER trg_dura_actualizar
    BEFORE UPDATE ON tapa_dura
    FOR EACH ROW
BEGIN
    IF NEW.codigo <> OLD.codigo THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No se permite modificar el codigo.';
END IF;
END$$


CREATE TRIGGER trg_blanda_eliminar
    BEFORE DELETE ON tapa_blanda
    FOR EACH ROW
BEGIN
    SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Debe eliminar el libro principal.';
END$$


    CREATE TRIGGER trg_dura_eliminar
        BEFORE DELETE ON tapa_dura
        FOR EACH ROW
    BEGIN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Debe eliminar el libro principal.';
END$$


-- Validacion de ventas y limite acumulado R2

        CREATE TRIGGER trg_venta_insertar
            BEFORE INSERT ON venta
            FOR EACH ROW
        BEGIN
            DECLARE v_rut VARCHAR(10) DEFAULT NULL;
    DECLARE v_acumulado BIGINT DEFAULT 0;
    DECLARE v_stock INT DEFAULT NULL;
    DECLARE v_clase VARCHAR(20);
    DECLARE v_precio INT DEFAULT NULL;

    IF NEW.cantidad IS NULL OR NEW.cantidad <= 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'La cantidad debe ser positiva.';
        END IF;

        -- Serializar las compras del mismo cliente

        SELECT rut INTO v_rut
        FROM cliente
        WHERE rut = NEW.rut_cliente
            FOR UPDATE;

        IF v_rut IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El cliente no existe.';
    END IF;

    SELECT COALESCE(SUM(cantidad), 0)
    INTO v_acumulado
    FROM venta
    WHERE rut_cliente = NEW.rut_cliente
        FOR SHARE;

    IF v_acumulado + NEW.cantidad > 5 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El cliente no puede superar los 5 libros comprados.';
END IF;

-- Proteger el stock frente a compras simultaneas

SELECT stock, clase_libro
INTO v_stock, v_clase
FROM libro
WHERE codigo = NEW.codigo_libro
    FOR UPDATE;

IF v_stock IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El libro no existe.';
END IF;

    IF v_stock < NEW.cantidad THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Stock insuficiente para realizar la venta.';
END IF;

    -- Comprobar el precio oficial segun el tipo

    IF v_clase = 'TAPA_BLANDA' THEN

SELECT CASE tipo
           WHEN 'BOLSILLO' THEN 5500
           WHEN 'CLASICO' THEN 11500
           END INTO v_precio
FROM tapa_blanda
WHERE codigo = NEW.codigo_libro
    FOR SHARE;

ELSEIF v_clase = 'TAPA_DURA' THEN

SELECT CASE tipo
           WHEN 'CLASICO' THEN 9000
           WHEN 'EDICION ESPECIAL' THEN 18000
           END INTO v_precio
FROM tapa_dura
WHERE codigo = NEW.codigo_libro
    FOR SHARE;

END IF;

    IF v_precio IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El libro no tiene una especializacion valida.';
END IF;

    IF NEW.precio_unitario IS NULL
        OR NEW.precio_unitario <> v_precio THEN

        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El precio de venta no corresponde al tipo de libro.';
END IF;
END$$


-- Registrar la venta y actualizar el inventario atomicamente

CREATE TRIGGER trg_venta_inventario
    AFTER INSERT ON venta
    FOR EACH ROW
BEGIN
    UPDATE libro
    SET estado = CASE
                     WHEN stock = NEW.cantidad THEN 'AGOTADO'
                     ELSE 'VENDIDO'
        END,
        rut_cliente = NEW.rut_cliente,
        stock = stock - NEW.cantidad
    WHERE codigo = NEW.codigo_libro;
    END$$


-- Proteger el historial comercial

    CREATE TRIGGER trg_venta_actualizar
        BEFORE UPDATE ON venta
        FOR EACH ROW
    BEGIN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'No se permite modificar una venta registrada.';
END$$


        CREATE TRIGGER trg_venta_eliminar
            BEFORE DELETE ON venta
            FOR EACH ROW
        BEGIN
            SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'No se permite eliminar una venta registrada.';
END$$

            DELIMITER ;
