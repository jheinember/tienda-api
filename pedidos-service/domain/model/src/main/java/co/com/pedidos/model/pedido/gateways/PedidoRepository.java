package co.com.pedidos.model.pedido.gateways;

import co.com.pedidos.model.pedido.Pedido;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface PedidoRepository {
    Mono<Pedido> guardar(Pedido pedido);
    Mono<Pedido> buscarPorId(Long id);
    Flux<Pedido> listarTodos();
    Flux<Pedido> listarPorCliente(String clienteEmail);
    Mono<Pedido> actualizarEstado(Pedido pedido);
}