package co.com.tienda.model.producto;

import java.math.BigDecimal;
import java.util.Map;

/**
 * VALUE OBJECT / RECORD DE DOMINIO: Resumen estadístico del catálogo activo.
 *
 * 📌 ENTREVISTA - Java Records (Java 16+ / 21):
 *    Genera automáticamente constructor canónico, getters inmutables, equals(), hashCode() y toString().
 *    Ideal para representar resultados de agregación o Value Objects sin estado mutable.
 */
public record ResumenCatalogo(
        long totalProductosActivos,
        long totalUnidadesEnStock,
        BigDecimal valorTotalInventario,
        Map<Categoria, Long> productosPorCategoria
) {
}