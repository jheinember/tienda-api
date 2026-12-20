package co.com.pedidos.r2dbc.repository;

import co.com.pedidos.r2dbc.entity.PedidoData;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface PedidoReactiveRepository extends ReactiveCrudRepository<PedidoData, Long> {
    Flux<PedidoData> findAllByClienteEmailIgnoreCase(String clienteEmail);
}