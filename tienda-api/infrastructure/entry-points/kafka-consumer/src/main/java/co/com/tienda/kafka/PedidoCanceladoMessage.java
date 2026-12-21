package co.com.tienda.kafka;

import java.time.Instant;
import java.util.List;

public record PedidoCanceladoMessage(
        String eventId,
        Long pedidoId,
        Instant ocurridoEn,
        List<ItemCancelado> items
) {
    public record ItemCancelado(Long productoId, Integer cantidad) {
    }
}