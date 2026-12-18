package co.com.tienda.model.producto.descuento;

import co.com.tienda.model.exceptions.producto.InvalidProductoException;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static co.com.tienda.model.constants.BusinessErrorMessage.DESCUENTO_PRECIO_INVALIDO;
import static co.com.tienda.model.constants.BusinessErrorMessage.MONTO_DESCUENTO_INVALIDO;

/**
 * ESTRATEGIA CONCRETA: Descuento de valor fijo (ej: -$20.00).
 * Protege la invariante del dominio: el precio final nunca puede quedar en cero o negativo.
 */
public class DescuentoMontoFijo implements DescuentoStrategy {

    private final BigDecimal montoDescuento;

    public DescuentoMontoFijo(BigDecimal montoDescuento) {
        if (montoDescuento == null || montoDescuento.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductoException(MONTO_DESCUENTO_INVALIDO);
        }
        this.montoDescuento = montoDescuento;
    }

    @Override
    public BigDecimal aplicar(BigDecimal precioOriginal) {
        BigDecimal resultado = precioOriginal.subtract(montoDescuento);
        if (resultado.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductoException(DESCUENTO_PRECIO_INVALIDO);
        }
        return resultado.setScale(2, RoundingMode.HALF_UP);
    }
}