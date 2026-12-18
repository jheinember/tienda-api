package co.com.pedidos.model.pedido;

import co.com.pedidos.model.producto.Producto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

public record Pedido(
        String pedidoId,
        Long productoId,
        String nombreProducto,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal total,
        Integer stockRestante,
        String estado,
        Instant fecha
) {
    public static Pedido confirmado(Producto producto, Integer cantidad) {
        BigDecimal precioRaw = producto.precio();
        BigDecimal precioUnitario = precioRaw.setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = precioRaw
                .multiply(BigDecimal.valueOf(cantidad))
                .setScale(2, RoundingMode.HALF_UP);

        return new Pedido(
                UUID.randomUUID().toString(),
                producto.id(),
                producto.nombre(),
                cantidad,
                precioUnitario,
                total,
                producto.stock(),
                "CONFIRMADO",
                Instant.now()
        );
    }
}6