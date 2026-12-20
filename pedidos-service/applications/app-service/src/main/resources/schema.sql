CREATE TABLE IF NOT EXISTS pedidos (
                                       id BIGSERIAL PRIMARY KEY,
                                       cliente_email VARCHAR(150) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    total NUMERIC(12, 2) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL,
    fecha_actualizacion TIMESTAMP NOT NULL
    );

CREATE TABLE IF NOT EXISTS pedido_items (
                                            id BIGSERIAL PRIMARY KEY,
                                            pedido_id BIGINT NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    producto_id BIGINT NOT NULL,
    nombre_producto VARCHAR(120) NOT NULL,
    precio_unitario NUMERIC(12, 2) NOT NULL,
    cantidad INTEGER NOT NULL,
    subtotal NUMERIC(12, 2) NOT NULL
    );

CREATE INDEX IF NOT EXISTS idx_pedido_items_pedido_id ON pedido_items (pedido_id);