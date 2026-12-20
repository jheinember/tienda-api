package co.com.pedidos.model.producto;

import java.math.BigDecimal;

public record ProductoInfo(Long id, String nombre, BigDecimal precio, Integer stock) {
}