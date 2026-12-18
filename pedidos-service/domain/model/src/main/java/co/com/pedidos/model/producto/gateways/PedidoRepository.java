package co.com.pedidos.model.pedido.gateways;

import co.com.pedidos.model.pedido.Pedido;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PedidoRepository {

    Mono<Pedido> guardar(Pedido pedido);

    Mono<Pedido> buscarPorId(String pedidoId);

    Flux<Pedido> listarTodos();
}