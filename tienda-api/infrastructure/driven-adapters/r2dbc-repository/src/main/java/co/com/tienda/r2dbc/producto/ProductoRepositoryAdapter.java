package co.com.tienda.r2dbc.producto;

import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import co.com.tienda.r2dbc.producto.mapper.ProductoDataMapper;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public class ProductoRepositoryAdapter implements ProductoRepository {

    private final ProductoReactiveRepository repository;
    private final ProductoDataMapper mapper;

    public ProductoRepositoryAdapter(ProductoReactiveRepository repository,
                                     ProductoDataMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Mono<Producto> guardar(Producto producto) {
        return repository.save(mapper.aData(producto)).map(mapper::aDominio);
    }

    @Override
    public Mono<Producto> buscarPorId(Long id) {
        return repository.findById(id)
                .map(mapper::aDominio)
                .filter(Producto::isActivo);
    }

    @Override
    public Flux<Producto> listarActivos() {
        return repository.findByActivoTrue().map(mapper::aDominio);
    }
}