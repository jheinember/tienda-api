package co.com.pedidos.model.producto;

import java.math.BigDecimal;

public record Producto(
        Long id,
        String nombre,
        String categoria,
        BigDecimal precio,
        Integer stock
) {
}
