package co.com.tienda.api.producto.dto;

import co.com.tienda.model.producto.Categoria;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String nombre,
        Categoria categoria,
        BigDecimal precio,
        int stock,
        boolean activo
) {
}