package co.com.tienda.model.producto;

import co.com.tienda.model.producto.descuento.TipoDescuento;

import java.math.BigDecimal;

public record CotizacionProducto(
        Long productoId,
        String nombre,
        BigDecimal precioOriginal,
        TipoDescuento descuentoAplicado,
        BigDecimal ahorro,
        BigDecimal precioFinal
) {
}