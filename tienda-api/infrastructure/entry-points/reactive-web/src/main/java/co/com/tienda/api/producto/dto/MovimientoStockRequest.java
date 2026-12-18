package co.com.tienda.api.producto.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * DTO DE ENTRADA PARA MUTACIONES DE STOCK (PATCH):
 * Valida en la frontera HTTP que la cantidad venga informada y sea mayor que 0.
 */
public record MovimientoStockRequest(
        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor que cero")
        Integer cantidad
) {
}