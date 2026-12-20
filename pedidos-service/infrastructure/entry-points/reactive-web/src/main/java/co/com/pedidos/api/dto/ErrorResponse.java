package co.com.pedidos.api.dto;

import java.time.LocalDateTime;

public record ErrorResponse(String message, int code, LocalDateTime timestamp) {
}