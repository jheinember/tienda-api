package co.com.pedidos.usecase.pedido;

import co.com.pedidos.model.constants.BusinessErrorMessage;
import co.com.pedidos.model.exceptions.pedido.PedidoNotFoundException;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import reactor.core.publisher.Mono;

public class ObtenerPedidoUseCase {

    private final PedidoRepository pedidoRepository;

    public ObtenerPedidoUseCase(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    public Mono<Pedido> ejecutar(Long id) {
        return pedidoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(new PedidoNotFoundException(
                        BusinessErrorMessage.PEDIDO_NO_ENCONTRADO + ": " + id)));
    }
}