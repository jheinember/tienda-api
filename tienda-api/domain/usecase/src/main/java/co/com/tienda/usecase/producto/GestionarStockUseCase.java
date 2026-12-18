package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.ProductoNotFoundException;
import co.com.tienda.model.notificacion.gateways.NotificacionGateway;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import reactor.core.publisher.Mono;

import static co.com.tienda.model.constants.BusinessErrorMessage.PRODUCTO_NO_ENCONTRADO;

public class GestionarStockUseCase {

    private static final int UMBRAL_STOCK_BAJO = 5;

    private final ProductoRepository productoRepository;
    private final NotificacionGateway notificacionGateway;

    public GestionarStockUseCase(ProductoRepository productoRepository,
                                 NotificacionGateway notificacionGateway) {
        this.productoRepository = productoRepository;
        this.notificacionGateway = notificacionGateway;
    }

    public Mono<Producto> descontar(Long id, int cantidad) {
        return productoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(() -> new ProductoNotFoundException(PRODUCTO_NO_ENCONTRADO + " (ID: " + id + ")")))
                .map(producto -> {
                    producto.descontarStock(cantidad);
                    return producto;
                })
                .flatMap(productoRepository::guardar)
                .flatMap(guardado -> {
                    if (guardado.getStock() <= UMBRAL_STOCK_BAJO) {
                        return notificacionGateway.notificarStockBajo(guardado)
                                .thenReturn(guardado);
                    }
                    return Mono.just(guardado);
                });
    }

    public Mono<Producto> reponer(Long id, int cantidad) {
        return productoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(() -> new ProductoNotFoundException(PRODUCTO_NO_ENCONTRADO + " (ID: " + id + ")")))
                .map(producto -> {
                    producto.reponerStock(cantidad);
                    return producto;
                })
                .flatMap(productoRepository::guardar);
    }
}