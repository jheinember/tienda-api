package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.ProductoNotFoundException;
import co.com.tienda.model.producto.CotizacionProducto;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.descuento.TipoDescuento;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

import static co.com.tienda.model.constants.BusinessErrorMessage.PRODUCTO_NO_ENCONTRADO;

public class CotizarProductoUseCase {

    private final ProductoRepository productoRepository;

    public CotizarProductoUseCase(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public Mono<CotizacionProducto> ejecutar(Long id, TipoDescuento tipoDescuento) {
        TipoDescuento estrategia = (tipoDescuento != null) ? tipoDescuento : TipoDescuento.NINGUNO;

        return productoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(() -> new ProductoNotFoundException(PRODUCTO_NO_ENCONTRADO + " (ID: " + id + ")")))
                .map(producto -> construirCotizacion(producto, estrategia));
    }

    private CotizacionProducto construirCotizacion(Producto producto, TipoDescuento estrategia) {
        BigDecimal precioFinal = producto.calcularPrecioFinal(estrategia);
        BigDecimal ahorro = producto.getPrecio().subtract(precioFinal);
        return new CotizacionProducto(
                producto.getId(),
                producto.getNombre(),
                producto.getPrecio(),
                estrategia,
                ahorro,
                precioFinal
        );
    }
}