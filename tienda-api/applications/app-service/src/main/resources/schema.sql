CREATE TABLE IF NOT EXISTS productos (
                                         id BIGSERIAL PRIMARY KEY,
                                         nombre VARCHAR(120) NOT NULL,
    categoria VARCHAR(60),
    precio DECIMAL(12, 2) NOT NULL,
    stock INT NOT NULL,
    activo BOOLEAN NOT NULL
    );

CREATE UNIQUE INDEX IF NOT EXISTS idx_productos_nombre_unico
    ON productos (LOWER(nombre));