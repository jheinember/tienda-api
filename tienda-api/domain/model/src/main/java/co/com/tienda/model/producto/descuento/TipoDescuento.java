package co.com.tienda.model.producto.descuento;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Implementaciones concretas del Patrón Strategy mediante Enum:
 * Evita cadenas de if/else y permite inyectar la estrategia directamente desde el endpoint.
 */
public enum TipoDescuento implements DescuentoStrategy {

    NINGUNO {
        @Override
        public BigDecimal aplicar(BigDecimal precioOriginal) {
            return precioOriginal.setScale(2, RoundingMode.HALF_UP);
        }
    },
    PORCENTAJE_10 {
        @Override
        public BigDecimal aplicar(BigDecimal precioOriginal) {
            return precioOriginal.multiply(new BigDecimal("0.90")).setScale(2, RoundingMode.HALF_UP);
        }
    },
    BLACK_FRIDAY_25 {
        @Override
        public BigDecimal aplicar(BigDecimal precioOriginal) {
            return precioOriginal.multiply(new BigDecimal("0.75")).setScale(2, RoundingMode.HALF_UP);
        }
    },
    FIJO_20 {
        @Override
        public BigDecimal aplicar(BigDecimal precioOriginal) {
            BigDecimal resultado = precioOriginal.subtract(new BigDecimal("20.00"));
            return resultado.compareTo(BigDecimal.ZERO) < 0
                    ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                    : resultado.setScale(2, RoundingMode.HALF_UP);
        }
    }
}