package co.com.pedidos.usecase.pedido;

import co.com.pedidos.model.constants.BusinessErrorMessage;
import co.com.pedidos.model.exceptions.pedido.PedidoNotFoundException;
import co.com.pedidos.model.pedido.EstadoPedido;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import co.com.pedidos.model.pedido.gateways.ProductoGateway;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class ActualizarEstadoPedidoUseCase {

    private final PedidoRepository pedidoRepository;
    private final ProductoGateway productoGateway;

    public ActualizarEstadoPedidoUseCase(PedidoRepository pedidoRepository, ProductoGateway productoGateway) {
        this.pedidoRepository = pedidoRepository;
        this.productoGateway = productoGateway;
    }

    public Mono<Pedido> ejecutar(Long id, EstadoPedido nuevoEstado) {
        return pedidoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(new PedidoNotFoundException(
                        BusinessErrorMessage.PEDIDO_NO_ENCONTRADO + ": " + id)))
                .map(pedido -> pedido.cambiarEstado(nuevoEstado))
                .flatMap(pedidoRepository::actualizarEstado)
                .flatMap(actualizado -> {
                    if (nuevoEstado == EstadoPedido.CANCELADO) {
                        return reponerStockItems(actualizado).thenReturn(actualizado);
                    }
                    return Mono.just(actualizado);
                });
    }

    private Mono<Void> reponerStockItems(Pedido pedido) {
        return Flux.fromIterable(pedido.getItems())
                .concatMap(item -> productoGateway.reponerStock(item.getProductoId(), item.getCantidad())
                        .onErrorResume(ex -> Mono.empty()))
                .then();
    }
}