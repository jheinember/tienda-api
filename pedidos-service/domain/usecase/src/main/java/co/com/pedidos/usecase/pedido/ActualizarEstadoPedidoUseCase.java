package co.com.pedidos.usecase.pedido;

import co.com.pedidos.model.constants.BusinessErrorMessage;
import co.com.pedidos.model.exceptions.pedido.PedidoNotFoundException;
import co.com.pedidos.model.pedido.EstadoPedido;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.PedidoCanceladoEvent;
import co.com.pedidos.model.pedido.gateways.PedidoEventPublisher;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.UUID;

public class ActualizarEstadoPedidoUseCase {

    private final PedidoRepository pedidoRepository;
    private final PedidoEventPublisher pedidoEventPublisher;

    public ActualizarEstadoPedidoUseCase(PedidoRepository pedidoRepository,
                                         PedidoEventPublisher pedidoEventPublisher) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoEventPublisher = pedidoEventPublisher;
    }

    public Mono<Pedido> ejecutar(Long id, EstadoPedido nuevoEstado) {
        return pedidoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(new PedidoNotFoundException(
                        BusinessErrorMessage.PEDIDO_NO_ENCONTRADO + ": " + id)))
                .map(pedido -> pedido.cambiarEstado(nuevoEstado))
                .flatMap(pedidoRepository::actualizarEstado)
                .flatMap(actualizado -> {
                    if (nuevoEstado == EstadoPedido.CANCELADO) {
                        PedidoCanceladoEvent evento = new PedidoCanceladoEvent(
                                UUID.randomUUID().toString(),
                                actualizado.getId(),
                                Instant.now(),
                                actualizado.getItems().stream()
                                        .map(item -> new PedidoCanceladoEvent.ItemCancelado(
                                                item.getProductoId(),
                                                item.getCantidad()
                                        ))
                                        .toList()
                        );
                        return pedidoEventPublisher.publicarCancelacion(evento)
                                .thenReturn(actualizado);
                    }
                    return Mono.just(actualizado);
                });
    }
}