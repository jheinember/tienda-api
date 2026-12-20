package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.ProductoNotFoundException;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import reactor.core.publisher.Mono;

import static co.com.tienda.model.constants.BusinessErrorMessage.PRODUCTO_NO_ENCONTRADO;

public class ObtenerProductoUseCase {

    private final ProductoRepository productoRepository;

    public ObtenerProductoUseCase(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public Mono<Producto> ejecutar(Long id) {
        return Mono.justOrEmpty(id)
                .flatMap(productoRepository::buscarPorId)
                .switchIfEmpty(Mono.error(() -> new ProductoNotFoundException(PRODUCTO_NO_ENCONTRADO + " (ID: " + id + ")")));
    }
}