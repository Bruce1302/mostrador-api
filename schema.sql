-- Extensión necesaria en PostgreSQL para generar UUIDs
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE tienda (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    codigo_tienda varchar(255) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    slug VARCHAR(120) NOT NULL UNIQUE,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    whatsapp VARCHAR(25) NOT NULL,
    horario VARCHAR(150),
    direccion VARCHAR(200),
    logo_url VARCHAR(500),
    color_primario VARCHAR(20) DEFAULT '#0F172A',
    color_secundario VARCHAR(20) DEFAULT '#F59E0B',
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP WITHOUT TIME ZONE,
    fecha_actualizacion TIMESTAMP WITHOUT TIME ZONE
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_tienda_slug ON tienda (slug);
CREATE INDEX IF NOT EXISTS idx_tienda_estado ON tienda (estado);
CREATE UNIQUE INDEX IF NOT EXISTS idx_tienda_codigo ON tienda (codigo_tienda);


CREATE TABLE IF NOT EXISTS usuario (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tienda_id UUID NOT NULL,
    username VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP WITHOUT TIME ZONE,
    fecha_actualizacion TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT fk_usuario_tienda FOREIGN KEY (tienda_id) REFERENCES tienda (id),
    CONSTRAINT uk_usuario_tienda_username UNIQUE (tienda_id, username)
);

CREATE INDEX IF NOT EXISTS idx_usuario_tienda ON usuario (tienda_id);

CREATE TABLE IF NOT EXISTS categoria (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tienda_id UUID NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP WITHOUT TIME ZONE,
    fecha_actualizacion TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT fk_categoria_tienda FOREIGN KEY (tienda_id) REFERENCES tienda (id),
    CONSTRAINT uk_categoria_tienda_nombre UNIQUE (tienda_id, nombre)
);

CREATE INDEX IF NOT EXISTS idx_categoria_tienda ON categoria (tienda_id);

CREATE TABLE IF NOT EXISTS producto (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tienda_id UUID NOT NULL,
    categoria_id UUID,
    nombre VARCHAR(255) NOT NULL,
    precio NUMERIC(10, 2) NOT NULL,
    descripcion_corta VARCHAR(255),
    tallas VARCHAR(255),
    colores VARCHAR(255),
    sabores VARCHAR(255),
    medidas VARCHAR(255),
    tamanos varchar(255),
    material VARCHAR(255),
    detalles_extra text,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    destacado BOOLEAN NOT NULL DEFAULT FALSE,
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP WITHOUT TIME ZONE,
    fecha_actualizacion TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT fk_producto_tienda FOREIGN KEY (tienda_id) REFERENCES tienda (id),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria (id)
);

CREATE INDEX IF NOT EXISTS idx_producto_tienda ON producto (tienda_id);
CREATE INDEX IF NOT EXISTS idx_producto_categoria ON producto (categoria_id);
CREATE INDEX IF NOT EXISTS idx_producto_vitrina
    ON producto (tienda_id, activo, disponible, destacado, fecha_creacion);

CREATE TABLE IF NOT EXISTS producto_imagen (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    producto_id UUID NOT NULL,
    url VARCHAR(255) NOT NULL,
    orden INTEGER NOT NULL,
    CONSTRAINT fk_producto_imagen_producto FOREIGN KEY (producto_id) REFERENCES producto (id) ON DELETE CASCADE,
    CONSTRAINT uk_producto_imagen_orden UNIQUE (producto_id, orden),
    CONSTRAINT chk_producto_imagen_orden CHECK (orden BETWEEN 1 AND 4)
);

CREATE INDEX IF NOT EXISTS idx_producto_imagen_producto ON producto_imagen (producto_id, orden);