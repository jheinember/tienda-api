package co.com.pedidos.model.pedido.gateways;

import co.com.pedidos.model.producto.ProductoInfo;
import reactor.core.publisher.Mono;

public interface ProductoGateway {
    Mono<ProductoInfo> obtenerPorId(Long productoId);
    Mono<Void> descontarStock(Long productoId, Integer cantidad);
    Mono<Void> reponerStock(Long productoId, Integer cantidad);
}