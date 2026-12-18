package co.com.pedidos.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CrearPedidoRequest(
        @NotNull Long productoId,
        @NotNull @Min(1) Integer cantidad,
        @NotNull BigDecimal precioEsperado
) {
}
