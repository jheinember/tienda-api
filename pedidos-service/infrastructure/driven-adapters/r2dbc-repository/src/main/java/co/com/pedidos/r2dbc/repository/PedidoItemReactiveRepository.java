package co.com.pedidos.r2dbc.repository;

import co.com.pedidos.r2dbc.entity.PedidoItemData;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface PedidoItemReactiveRepository extends ReactiveCrudRepository<PedidoItemData, Long> {
    Flux<PedidoItemData> findAllByPedidoId(Long pedidoId);
}