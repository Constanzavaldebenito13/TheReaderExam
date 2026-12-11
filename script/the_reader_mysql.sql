-- The Reader | MySQL 8.0.16 o posterior | Instalacion inicial
CREATE DATABASE IF NOT EXISTS the_reader
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE the_reader;

-- Entidades y restricciones
CREATE TABLE cliente (
    rut VARCHAR(10) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    nombre_completo VARCHAR(150) NOT NULL,
    telefono CHAR(9) NOT NULL,
    CHECK (REGEXP_LIKE(rut, '^(0|[1-9][0-9]{0,7})-[0-9K]$', 'c')),
    CHECK (CHAR_LENGTH(TRIM(nombre_completo)) > 0),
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
        REFERENCES cliente(rut) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CHECK (REGEXP_LIKE(codigo, '^[A-Z]{3}[0-9]{3}$', 'c')),
    CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CHECK (CHAR_LENGTH(TRIM(autor)) > 0),
    CHECK (CHAR_LENGTH(TRIM(editorial)) > 0),
    CHECK (stock BETWEEN 0 AND 10000),
    CHECK ((clase_libro = 'TAPA_BLANDA' AND stock <= 2000)
        OR (clase_libro = 'TAPA_DURA' AND stock <= 1000)),
    CHECK ((estado = 'DISPONIBLE' AND stock > 0)
        OR estado = 'VENDIDO'
        OR (estado = 'AGOTADO' AND stock = 0))
) ENGINE = InnoDB;

CREATE TABLE tapa_blanda (
    codigo CHAR(6) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    tipo ENUM('BOLSILLO', 'CLASICO') NOT NULL,
    plastificado ENUM('MATE', 'BRILLANTE', 'SIN LAMINAR') NOT NULL,
    CONSTRAINT fk_blanda_libro FOREIGN KEY (codigo)
        REFERENCES libro(codigo) ON DELETE CASCADE ON UPDATE RESTRICT,
    CHECK (tipo IN ('BOLSILLO', 'CLASICO')),
    CHECK (plastificado IN ('MATE', 'BRILLANTE', 'SIN LAMINAR'))
) ENGINE = InnoDB;

CREATE TABLE tapa_dura (
    codigo CHAR(6) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    tipo ENUM('CLASICO', 'EDICION ESPECIAL') NOT NULL,
    cubierta ENUM('SI', 'NO') NOT NULL,
    CONSTRAINT fk_dura_libro FOREIGN KEY (codigo)
        REFERENCES libro(codigo) ON DELETE CASCADE ON UPDATE RESTRICT,
    CHECK (tipo IN ('CLASICO', 'EDICION ESPECIAL')),
    CHECK (cubierta IN ('SI', 'NO'))
) ENGINE = InnoDB;

CREATE TABLE venta (
    id_venta BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo_libro CHAR(6) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    rut_cliente VARCHAR(10) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario INT NOT NULL CHECK (precio_unitario > 0),
    fecha DATETIME NOT NULL,
    CONSTRAINT fk_venta_libro FOREIGN KEY (codigo_libro)
        REFERENCES libro(codigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_venta_cliente FOREIGN KEY (rut_cliente)
        REFERENCES cliente(rut) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

DELIMITER $$

-- R2: serializar asociaciones por cliente y consultar datos actuales.
CREATE PROCEDURE validar_asociacion(
    IN p_rut VARCHAR(10) CHARACTER SET ascii COLLATE ascii_bin,
    IN p_codigo CHAR(6) CHARACTER SET ascii COLLATE ascii_bin,
    IN p_estado VARCHAR(10),
    IN p_validar_r2 BOOLEAN
)
BEGIN
    DECLARE v_rut VARCHAR(10) CHARACTER SET ascii COLLATE ascii_bin DEFAULT NULL;
    DECLARE v_cantidad INT;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_rut = NULL;

    IF p_estado = 'VENDIDO' AND p_rut IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Un libro vendido debe tener un cliente asociado.';
    END IF;

    IF p_rut IS NOT NULL AND p_validar_r2 THEN
        SELECT rut INTO v_rut FROM cliente WHERE rut = p_rut FOR UPDATE;
        IF v_rut IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El cliente no existe.';
        END IF;
        SELECT COUNT(*) INTO v_cantidad FROM libro
            WHERE rut_cliente = p_rut AND codigo <> p_codigo FOR SHARE;
        IF v_cantidad >= 5 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El cliente ya tiene el maximo de 5 libros asociados.';
        END IF;
    END IF;
END$$

CREATE TRIGGER trg_cliente_actualizar BEFORE UPDATE ON cliente
FOR EACH ROW
BEGIN
    IF NEW.rut <> OLD.rut THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se permite modificar el RUT.';
    END IF;
END$$

CREATE TRIGGER trg_libro_insertar BEFORE INSERT ON libro
FOR EACH ROW
    CALL validar_asociacion(NEW.rut_cliente, NEW.codigo, NEW.estado, TRUE)$$

CREATE TRIGGER trg_libro_actualizar BEFORE UPDATE ON libro
FOR EACH ROW
BEGIN
    IF NEW.codigo <> OLD.codigo OR NEW.clase_libro <> OLD.clase_libro THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El codigo y la especializacion son inmutables.';
    END IF;
    IF NEW.estado <> OLD.estado AND NOT (
        (OLD.estado = 'DISPONIBLE' AND NEW.estado = 'VENDIDO')
        OR (OLD.estado = 'VENDIDO' AND NEW.estado = 'AGOTADO')
        OR (OLD.estado = 'DISPONIBLE' AND NEW.estado = 'AGOTADO' AND NEW.stock = 0)
        OR (OLD.estado = 'AGOTADO' AND NEW.estado = 'DISPONIBLE' AND NEW.stock > 0)
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Transicion de estado no permitida.';
    END IF;
    CALL validar_asociacion(NEW.rut_cliente, NEW.codigo, NEW.estado,
        NOT (NEW.rut_cliente <=> OLD.rut_cliente));
END$$

-- Cada subtipo debe corresponder al discriminador del libro principal.
CREATE TRIGGER trg_blanda_insertar BEFORE INSERT ON tapa_blanda
FOR EACH ROW
BEGIN
    IF NOT EXISTS (SELECT 1 FROM libro WHERE codigo = NEW.codigo AND clase_libro = 'TAPA_BLANDA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Especializacion de tapa blanda incorrecta.';
    END IF;
END$$

CREATE TRIGGER trg_dura_insertar BEFORE INSERT ON tapa_dura
FOR EACH ROW
BEGIN
    IF NOT EXISTS (SELECT 1 FROM libro WHERE codigo = NEW.codigo AND clase_libro = 'TAPA_DURA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Especializacion de tapa dura incorrecta.';
    END IF;
END$$

CREATE TRIGGER trg_blanda_actualizar BEFORE UPDATE ON tapa_blanda
FOR EACH ROW
BEGIN
    IF NEW.codigo <> OLD.codigo THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se permite modificar el codigo.';
    END IF;
END$$

CREATE TRIGGER trg_dura_actualizar BEFORE UPDATE ON tapa_dura
FOR EACH ROW
BEGIN
    IF NEW.codigo <> OLD.codigo THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se permite modificar el codigo.';
    END IF;
END$$

CREATE TRIGGER trg_blanda_eliminar BEFORE DELETE ON tapa_blanda
FOR EACH ROW
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Debe eliminar el libro principal.'$$

CREATE TRIGGER trg_dura_eliminar BEFORE DELETE ON tapa_dura
FOR EACH ROW
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Debe eliminar el libro principal.'$$

DELIMITER ;
