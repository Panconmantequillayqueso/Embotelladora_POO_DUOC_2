DROP DATABASE IF EXISTS embotelladora;
CREATE DATABASE embotelladora CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE embotelladora;

CREATE TABLE producto (
    codigo                VARCHAR(15)   NOT NULL,
    nombre                VARCHAR(30)   NOT NULL,
    precio_unitario       DECIMAL(10,2) NOT NULL,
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
    rut                   VARCHAR(15)   NOT NULL,
    nombre                VARCHAR(30)   NOT NULL,
    direccion             VARCHAR(50)   NOT NULL,
    telefono              VARCHAR(15)   NOT NULL,
    CONSTRAINT  pk_rut PRIMARY KEY (rut),
    CONSTRAINT   PRIMARY KEY (rut),
);

CREATE TABLE despacho (
    numero_despacho       VARCHAR(15)   NOT NULL,
    fecha                 DATE          NOT NULL,
    cliente               VARCHAR(15)   NOT NULL,
    estado                VARCHAR(10)   NOT NULL,
    CONSTRAINT pk_numero_despacho PRIMARY KEY (numero_despacho),
    CONSTRAINT fk_cliente FOREIGN KEY (cliente) REFERENCES cliente (rut)
);

CREATE TABLE detalle_despacho (
    producto              VARCHAR(15)   NOT NULL,
    cantidad              INT           NOT NULL,
    precio_unitario       DECIMAL(10,2) NOT NULL,
    despacho              VARCHAR(15)   NOT NULL,
    CONSTRAINT pk_detalle_producto PRIMARY KEY (producto),
    CONSTRAINT pk_detalle_despacho PRIMARY KEY (despacho),
    CONSTRAINT fk_producto         FOREIGN KEY (producto) REFERENCES producto(codigo),
    CONSTRAINT fk_despacho         FOREIGN KEY (despacho) REFERENCES despacho(numero_despacho)
)