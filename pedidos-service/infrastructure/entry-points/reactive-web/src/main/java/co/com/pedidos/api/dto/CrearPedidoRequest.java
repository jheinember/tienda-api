package co.com.pedidos.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record CrearPedidoRequest(
        @NotBlank(message = "El email del cliente es obligatorio")
        @Email(message = "El email del cliente no tiene un formato válido")
        String clienteEmail,

        @NotEmpty(message = "El pedido debe incluir al menos un item")
        @Valid
        List<ItemPedidoRequest> items
) {
}