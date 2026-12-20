package co.com.pedidos.usecase.pedido;

import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import reactor.core.publisher.Flux;

public class ListarPedidosUseCase {

    private final PedidoRepository pedidoRepository;

    public ListarPedidosUseCase(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    public Flux<Pedido> ejecutar(String clienteEmail) {
        if (clienteEmail == null || clienteEmail.isBlank()) {
            return pedidoRepository.listarTodos();
        }
        return pedidoRepository.listarPorCliente(clienteEmail.trim());
    }
}