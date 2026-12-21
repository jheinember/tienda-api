package co.com.pedidos.model.pedido;

import java.time.Instant;
import java.util.List;

public record PedidoCanceladoEvent(
        String eventId,
        Long pedidoId,
        Instant ocurridoEn,
        List<ItemCancelado> items
) {
    public record ItemCancelado(Long productoId, Integer cantidad) {
    }
}