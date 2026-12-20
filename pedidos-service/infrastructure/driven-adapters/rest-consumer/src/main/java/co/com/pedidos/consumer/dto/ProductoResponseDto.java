package co.com.pedidos.consumer.dto;

import java.math.BigDecimal;

public record ProductoResponseDto(Long id, String nombre, BigDecimal precio, Integer stock) {
}