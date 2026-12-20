package co.com.pedidos.api.dto;

import java.math.BigDecimal;

public record PedidoItemResponse(
        Long id,
        Long productoId,
        String nombreProducto,
        BigDecimal precioUnitario,
        Integer cantidad,
        BigDecimal subtotal
) {
}
