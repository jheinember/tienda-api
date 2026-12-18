package co.com.tienda.model.producto;

import co.com.tienda.model.exceptions.producto.InvalidProductoException;

import java.math.BigDecimal;

import static co.com.tienda.model.constants.BusinessErrorMessage.URL_DESCARGA_INVALIDA;

/**
 * SUBCLASE DE DOMINIO: Producto Digital.
 *
 * 📌 ENTREVISTA - Polimorfismo en acción:
 *    Sobrescribe calcularCostoEnvio() retornando BigDecimal.ZERO porque se entrega
 *    mediante descarga electrónica. Si un carrito suma el envío de una lista de
 *    List<Producto>, cada instancia ejecuta su propia versión en tiempo de ejecución.
 */
public class ProductoDigital extends Producto {

    private final String urlDescarga;

    protected ProductoDigital(Long id, String nombre, Categoria categoria, BigDecimal precio,
                              int stock, boolean activo, String urlDescarga) {
        super(id, nombre, categoria, precio, stock, activo);
        this.urlDescarga = urlDescarga;
    }

    public static ProductoDigital crear(String nombre, Categoria categoria, BigDecimal precio,
                                        int stock, String urlDescarga) {
        validarProducto(nombre, categoria, precio, stock);
        if (urlDescarga == null || (!urlDescarga.startsWith("http://") && !urlDescarga.startsWith("https://"))) {
            throw new InvalidProductoException(URL_DESCARGA_INVALIDA);
        }
        return new ProductoDigital(null, nombre.trim(), categoria, precio, stock, true, urlDescarga.trim());
    }

    public static ProductoDigital buscarPorId(Long id, String nombre, Categoria categoria, BigDecimal precio,
                                              int stock, boolean activo, String urlDescarga) {
        return new ProductoDigital(id, nombre, categoria, precio, stock, activo, urlDescarga);
    }

    @Override
    public BigDecimal calcularCostoEnvio() {
        return BigDecimal.ZERO;
    }

    public String getUrlDescarga() {
        return urlDescarga;
    }
}