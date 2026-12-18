package co.com.pedidos.usecase.crearpedido;

import co.com.pedidos.model.pedido.NegocioPedidoException;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.producto.gateways.ProductoGateway;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public class CrearPedidoUseCase {

    private final ProductoGateway productoGateway;

    public CrearPedidoUseCase(ProductoGateway productoGateway) {
        this.productoGateway = productoGateway;
    }

    public Mono<Pedido> ejecutar(Long productoId, Integer cantidad,
                                 BigDecimal precioEsperado, String authHeader) {
        return productoGateway.obtenerPorId(productoId, authHeader)
                .flatMap(producto -> {
                    if (producto.precio() == null || producto.precio().compareTo(precioEsperado) != 0) {
                        return Mono.error(new NegocioPedidoException(
                                409,
                                "El precio cambio. Catalogo: " + producto.precio()
                                        + ", enviado: " + precioEsperado
                        ));
                    }
                    if (producto.stock() == null || producto.stock() < cantidad) {
                        return Mono.error(new NegocioPedidoException(
                                409,
                                "Stock insuficiente. Disponible: " + producto.stock()
                        ));
                    }
                    return productoGateway.descontarStock(producto.id(), cantidad, authHeader)
                            .map(actualizado -> Pedido.confirmado(actualizado, cantidad));
                });
    }
}
