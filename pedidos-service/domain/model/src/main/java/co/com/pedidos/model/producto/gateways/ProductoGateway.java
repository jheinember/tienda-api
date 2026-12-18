package co.com.pedidos.model.producto.gateways;

import co.com.pedidos.model.producto.Producto;
import reactor.core.publisher.Mono;

public interface ProductoGateway {

    Mono<Producto> obtenerPorId(Long id, String authHeader);

    Mono<Producto> descontarStock(Long id, Integer cantidad, String authHeader);
}
