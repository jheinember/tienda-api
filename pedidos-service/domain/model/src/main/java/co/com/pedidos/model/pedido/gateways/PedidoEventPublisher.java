package co.com.pedidos.model.pedido.gateways;

import co.com.pedidos.model.pedido.PedidoCanceladoEvent;
import reactor.core.publisher.Mono;

public interface PedidoEventPublisher {
    Mono<Void> publicarCancelacion(PedidoCanceladoEvent event);
}