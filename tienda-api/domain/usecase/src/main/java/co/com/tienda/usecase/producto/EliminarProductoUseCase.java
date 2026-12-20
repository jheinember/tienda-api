package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.ProductoNotFoundException;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import reactor.core.publisher.Mono;

import static co.com.tienda.model.constants.BusinessErrorMessage.PRODUCTO_NO_ENCONTRADO;

public class EliminarProductoUseCase {

    private final ProductoRepository productoRepository;

    public EliminarProductoUseCase(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public Mono<Void> ejecutar(Long id) {
        return productoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(() -> new ProductoNotFoundException(PRODUCTO_NO_ENCONTRADO + " (ID: " + id + ")")))
                .doOnNext(Producto::desactivar)
                .flatMap(productoRepository::guardar)
                .then();
    }
}