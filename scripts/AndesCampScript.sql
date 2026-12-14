-- =====================================================================
-- AndesCamp - Base de datos (MySQL 8)
-- Modelo relacional con tablas catálogo e herencia en tabla única.
-- =====================================================================

DROP DATABASE IF EXISTS andescamp;
CREATE DATABASE andescamp CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE andescamp;

-- 1. Tabla de clientes (entidad relacionada 1 a N)
CREATE TABLE cliente (
    rut       VARCHAR(12)  NOT NULL,
    nombre    VARCHAR(60)  NOT NULL,
    telefono  CHAR(9)      NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

-- 2. Catálogo de tipos de equipo (coincide con los IDs del enum TipoEquipo)
CREATE TABLE tipo_equipo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_equipo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_equipo_desc UNIQUE (descripcion)
);

-- 3. Catálogo de estados de arriendo (coincide con los IDs del enum EstadoArriendo)
CREATE TABLE estado_arriendo (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_estado_arriendo PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_arriendo_desc UNIQUE (descripcion)
);

-- 4. Tabla principal de equipos (datos comunes + columnas propias por subclase)
CREATE TABLE equipo_camping (
    codigo              VARCHAR(7)   NOT NULL,
    id_tipo             INT          NOT NULL,
    id_estado           INT          NOT NULL,
    rut_cliente         VARCHAR(12)  NOT NULL,
    marca               VARCHAR(30)  NOT NULL,
    anio_compra         INT          NOT NULL,
    dias_arriendo       INT          NOT NULL,
    -- Columnas propias de Carpa
    capacidad           INT          NULL,
    temporada           VARCHAR(20)  NULL,
    -- Columnas propias de SacoDormir
    temperatura_minima  INT          NULL,
    relleno             VARCHAR(20)  NULL,
    -- Columnas propias de Cocinilla
    combustible         VARCHAR(20)  NULL,
    quemadores          INT          NULL,
    CONSTRAINT pk_equipo_camping PRIMARY KEY (codigo),
    CONSTRAINT fk_equipo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_equipo (id_tipo),
    CONSTRAINT fk_equipo_estado FOREIGN KEY (id_estado) REFERENCES estado_arriendo (id_estado),
    CONSTRAINT fk_equipo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_equipo_anio CHECK (anio_compra >= 2015),
    CONSTRAINT ck_equipo_dias CHECK (dias_arriendo BETWEEN 1 AND 30),
    CONSTRAINT ck_equipo_capacidad CHECK (capacidad IS NULL OR capacidad BETWEEN 1 AND 8),
    CONSTRAINT ck_equipo_temperatura CHECK (temperatura_minima IS NULL OR temperatura_minima BETWEEN -20 AND 15),
    CONSTRAINT ck_equipo_quemadores CHECK (quemadores IS NULL OR quemadores BETWEEN 1 AND 4)
);

-- Carga inicial de catálogos
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES
    (1, 'Carpa'),
    (2, 'Saco de dormir'),
    (3, 'Cocinilla');

INSERT INTO estado_arriendo (id_estado, descripcion) VALUES
    (1, 'Reservado'),
    (2, 'Entregado'),
    (3, 'Devuelto');

-- Clientes de prueba con RUT válido
INSERT INTO cliente (rut, nombre, telefono) VALUES
    ('12345678-5', 'Camila Rojas', '987654321'),
    ('18765432-7', 'Matías Soto', '912345678');

-- Equipos de ejemplo asociados a los clientes de prueba
INSERT INTO equipo_camping (
    codigo, id_tipo, id_estado, rut_cliente, marca, anio_compra, dias_arriendo,
    capacidad, temporada, temperatura_minima, relleno, combustible, quemadores
) VALUES
    ('CAR-001', 1, 1, '12345678-5', 'Doite', 2023, 5, 4, 'VERANO', NULL, NULL, NULL, NULL),
    ('SAC-001', 2, 2, '18765432-7', 'Lippi', 2024, 3, NULL, NULL, -5, 'PLUMA', NULL, NULL);