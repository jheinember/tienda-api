package co.com.pedidos.consumer.dto;

import co.com.pedidos.model.producto.Producto;

import java.math.BigDecimal;

public record ProductoDto(
        Long id,
        String nombre,
        String categoria,
        BigDecimal precio,
        Integer stock
) {
    public Producto toDomain() {
        return new Producto(id, nombre, categoria, precio, stock);
    }
}
