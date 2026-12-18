package co.com.tienda.model.producto.descuento;

import java.math.BigDecimal;

/**
 * PATRÓN STRATEGY (Interfaz):
 * Define el contrato polimórfico para calcular descuentos sobre el precio base.
 * Cumple el Principio Abierto/Cerrado (OCP): podemos agregar nuevas campañas
 * sin modificar la entidad Producto ni los casos de uso.
 */
@FunctionalInterface
public interface DescuentoStrategy {

    BigDecimal aplicar(BigDecimal precioOriginal);
}