package co.com.tienda.model.producto.descuento;

import co.com.tienda.model.exceptions.producto.InvalidProductoException;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static co.com.tienda.model.constants.BusinessErrorMessage.PORCENTAJE_DESCUENTO_INVALIDO;

/**
 * ESTRATEGIA CONCRETA: Descuento porcentual (ej: 15% de descuento).
 */
public class DescuentoPorcentaje implements DescuentoStrategy {

    private static final BigDecimal CIEN = new BigDecimal("100");
    private final BigDecimal porcentaje;

    public DescuentoPorcentaje(BigDecimal porcentaje) {
        if (porcentaje == null || porcentaje.compareTo(BigDecimal.ZERO) <= 0
                || porcentaje.compareTo(CIEN) >= 0) {
            throw new InvalidProductoException(PORCENTAJE_DESCUENTO_INVALIDO);
        }
        this.porcentaje = porcentaje;
    }

    @Override
    public BigDecimal aplicar(BigDecimal precioOriginal) {
        BigDecimal factor = BigDecimal.ONE.subtract(porcentaje.divide(CIEN, 4, RoundingMode.HALF_UP));
        return precioOriginal.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }
}