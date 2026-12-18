package co.com.tienda.model.producto.descuento;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * PATRÓN NULL OBJECT + STRATEGY:
 * Evita pasar 'null' cuando un producto no tiene promoción activa,
 * eliminando verificaciones "if (estrategia != null)" en todo el dominio.
 */
public class SinDescuento implements DescuentoStrategy {

    @Override
    public BigDecimal aplicar(BigDecimal precioOriginal) {
        return precioOriginal.setScale(2, RoundingMode.HALF_UP);
    }
}