package co.com.pedidos.api.dto;

import co.com.pedidos.model.pedido.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record ActualizarEstadoRequest(
        @NotNull(message = "El nuevo estado es obligatorio")
        EstadoPedido estado
) {
}