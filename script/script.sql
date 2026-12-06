DROP DATABASE IF EXISTS embotelladora;
CREATE DATABASE embotelladora CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE embotelladora;

CREATE TABLE producto (
    codigo                VARCHAR(15)   NOT NULL,
    nombre                VARCHAR(30)    NOT NULL,
    precio_unitario       DECIMAL(10,2)   NOT NULL,
    stock                 INT           NOT NULL,
    volumen_ml            INT           NOT NULL,
    nivel_gasificacion    DECIMAL(5,2)  NULL,
    sabor                 VARCHAR(20)   NULL,
    porcentaje_fruta      DECIMAL(5,2)  NULL, 
    contiene_conservantes BOOLEAN       NULL,
    tipo_agua             VARCHAR(15)   NULL,
    origen                VARCHAR(30)   NULL,
    CONSTRAINT pk_producto PRIMARY KEY (codigo),
    CONSTRAINT ck_stock CHECK (stock > 0),
    CONSTRAINT ck_porcentaje_fruta CHECK (porcentaje_fruta BETWEEN 0 AND 100),
);

CREATE TABLE cliente (
    rut VARCHAR(15) NOT NULL,
    nombre VARCHAR(30) NOT NULL,
    direccion VARCHAR(50) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    CONSTRAINT  pk_rut PRIMARY KEY (rut),
    CONSTRAINT   PRIMARY KEY (rut),
);

CREATE TABLE despacho (
    
);
