package co.com.pedidos.api.dto;

import co.com.pedidos.model.pedido.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        String clienteEmail,
        EstadoPedido estado,
        BigDecimal total,
        List<PedidoItemResponse> items,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
}