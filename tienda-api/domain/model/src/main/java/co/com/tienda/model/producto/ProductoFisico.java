package co.com.tienda.model.producto;

import co.com.tienda.model.exceptions.producto.InvalidProductoException;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static co.com.tienda.model.constants.BusinessErrorMessage.PESO_INVALIDO;

/**
 * SUBCLASE DE DOMINIO: Producto Físico.
 *
 * 📌 ENTREVISTA - Herencia y super():
 *    Extiende de Producto (relación "ES UN") y delega en super(...) la inicialización
 *    de los atributos comunes, reutilizando validarProducto(...) y agregando su propio
 *    estado (pesoKg) y su regla de negocio específica para calcular el costo de envío.
 */
public class ProductoFisico extends Producto {

    private static final BigDecimal TARIFA_BASE = new BigDecimal("5.00");
    private static final BigDecimal COSTO_POR_KG = new BigDecimal("2.00");

    private final BigDecimal pesoKg;

    protected ProductoFisico(Long id, String nombre, Categoria categoria, BigDecimal precio,
                             int stock, boolean activo, BigDecimal pesoKg) {
        super(id, nombre, categoria, precio, stock, activo);
        this.pesoKg = pesoKg;
    }

    public static ProductoFisico crear(String nombre, Categoria categoria, BigDecimal precio,
                                       int stock, BigDecimal pesoKg) {
        validarProducto(nombre, categoria, precio, stock);
        if (pesoKg == null || pesoKg.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductoException(PESO_INVALIDO);
        }
        return new ProductoFisico(null, nombre.trim(), categoria, precio, stock, true, pesoKg);
    }

    public static ProductoFisico buscarPorId(Long id, String nombre, Categoria categoria, BigDecimal precio,
                                             int stock, boolean activo, BigDecimal pesoKg) {
        return new ProductoFisico(id, nombre, categoria, precio, stock, activo, pesoKg);
    }

    @Override
    public BigDecimal calcularCostoEnvio() {
        return TARIFA_BASE
                .add(COSTO_POR_KG.multiply(pesoKg))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getPesoKg() {
        return pesoKg;
    }
}