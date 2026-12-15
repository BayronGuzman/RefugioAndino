DROP DATABASE IF EXISTS andes;
CREATE DATABASE andes CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE andes;

CREATE TABLE tipo_equipo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_equipo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_equipo_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
    id               INT          NOT NULL AUTO_INCREMENT,
    rut              VARCHAR(10)  NOT NULL,
    nombre_completo  VARCHAR(60)  NOT NULL,
    telefono         CHAR(9)      NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT uq_cliente_rut UNIQUE (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

CREATE TABLE equipo (
    id             INT          NOT NULL AUTO_INCREMENT,
    id_tipo        INT          NOT NULL,
    codigo         VARCHAR(8)   NOT NULL,
    marca          VARCHAR(30)  NOT NULL,
    dias_arriendo  INT          NOT NULL,
    estado         VARCHAR(20)  NOT NULL,
    id_cliente     INT          NOT NULL,
    personas       INT          NULL,
    temporada      VARCHAR(20)  NULL,
    confort        INT          NULL,
    relleno        VARCHAR(20)  NULL,
    litros         INT          NULL,
    uso            VARCHAR(20)  NULL,
    higienizado    BOOLEAN      NULL,
    CONSTRAINT pk_equipo PRIMARY KEY (id),
    CONSTRAINT uq_equipo_codigo UNIQUE (codigo),
    CONSTRAINT fk_equipo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_equipo (id_tipo),
    CONSTRAINT fk_equipo_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT ck_equipo_dias CHECK (dias_arriendo BETWEEN 1 AND 30),
    CONSTRAINT ck_equipo_estado CHECK (estado IN ('Reservado', 'En arriendo', 'Devuelto', 'Finalizado')),
    CONSTRAINT ck_equipo_personas CHECK (personas BETWEEN 1 AND 8),
    CONSTRAINT ck_equipo_confort CHECK (confort BETWEEN -30 AND 10),
    CONSTRAINT ck_equipo_litros CHECK (litros BETWEEN 20 AND 100)
);

INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (1, 'Carpa');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (2, 'Saco de dormir');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (3, 'Mochila');
