package co.com.pedidos.r2dbc.adapter;

import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import co.com.pedidos.r2dbc.entity.PedidoData;
import co.com.pedidos.r2dbc.entity.PedidoItemData;
import co.com.pedidos.r2dbc.mapper.PedidoEntityMapper;
import co.com.pedidos.r2dbc.repository.PedidoItemReactiveRepository;
import co.com.pedidos.r2dbc.repository.PedidoReactiveRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Repository
public class PedidoRepositoryAdapter implements PedidoRepository {

    private final PedidoReactiveRepository pedidoRepository;
    private final PedidoItemReactiveRepository itemRepository;
    private final PedidoEntityMapper mapper;
    private final TransactionalOperator transactionalOperator;

    public PedidoRepositoryAdapter(PedidoReactiveRepository pedidoRepository,
                                   PedidoItemReactiveRepository itemRepository,
                                   PedidoEntityMapper mapper,
                                   TransactionalOperator transactionalOperator) {
        this.pedidoRepository = pedidoRepository;
        this.itemRepository = itemRepository;
        this.mapper = mapper;
        this.transactionalOperator = transactionalOperator;
    }

    @Override
    public Mono<Pedido> guardar(Pedido pedido) {
        return pedidoRepository.save(mapper.toData(pedido))
                .flatMap(savedData -> {
                    List<PedidoItemData> itemsData = pedido.getItems().stream()
                            .map(item -> mapper.toItemData(item, savedData.getId()))
                            .toList();
                    return itemRepository.saveAll(itemsData)
                            .collectList()
                            .map(savedItems -> mapper.toDomain(savedData, savedItems));
                })
                .as(transactionalOperator::transactional);
    }

    @Override
    public Mono<Pedido> buscarPorId(Long id) {
        return pedidoRepository.findById(id)
                .flatMap(this::cargarConItems);
    }

    @Override
    public Flux<Pedido> listarTodos() {
        return pedidoRepository.findAll()
                .concatMap(this::cargarConItems);
    }

    @Override
    public Flux<Pedido> listarPorCliente(String clienteEmail) {
        return pedidoRepository.findAllByClienteEmailIgnoreCase(clienteEmail)
                .concatMap(this::cargarConItems);
    }

    @Override
    public Mono<Pedido> actualizarEstado(Pedido pedido) {
        return pedidoRepository.save(mapper.toData(pedido))
                .flatMap(this::cargarConItems)
                .as(transactionalOperator::transactional);
    }

    private Mono<Pedido> cargarConItems(PedidoData data) {
        return itemRepository.findAllByPedidoId(data.getId())
                .collectList()
                .map(items -> mapper.toDomain(data, items));
    }
}