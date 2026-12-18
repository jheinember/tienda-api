package co.com.tienda.api.producto.dto;

import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;

import java.math.BigDecimal;

public record ProductoResponse(
        Long id,
        String nombre,
        Categoria categoria,
        BigDecimal precio,
        int stock,
        boolean activo
) {
    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getCategoria(),
                p.getPrecio(),
                p.getStock(),
                p.isActivo()
        );
    }
}