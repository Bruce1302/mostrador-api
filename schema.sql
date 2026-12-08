-- Extensión necesaria en PostgreSQL para generar UUIDs
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE tienda (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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