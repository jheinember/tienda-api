package co.com.tienda.r2dbc;

import co.com.tienda.model.exceptions.producto.ProductoDuplicadoException;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import co.com.tienda.r2dbc.mapper.ProductoDataMapper;
import io.r2dbc.spi.R2dbcException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static co.com.tienda.model.constants.BusinessErrorMessage.PRODUCTO_DUPLICADO;

@Repository
public class ProductoRepositoryAdapter implements ProductoRepository {

    private static final String POSTGRES_UNIQUE_VIOLATION = "23505";

    private final ProductoReactiveRepository repository;
    private final ProductoDataMapper mapper;

    public ProductoRepositoryAdapter(ProductoReactiveRepository repository,
                                     ProductoDataMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Mono<Producto> guardar(Producto producto) {
        return repository.save(mapper.aData(producto))
                .map(mapper::aDominio)
                .onErrorMap(this::esClaveDuplicada,
                        ex -> new ProductoDuplicadoException(PRODUCTO_DUPLICADO));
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

    @Override
    public Mono<Boolean> existePorNombre(String nombre) {
        return repository.existsByNombreIgnoreCase(nombre);
    }

    private boolean esClaveDuplicada(Throwable ex) {
        if (ex instanceof DuplicateKeyException) {
            return true;
        }
        if (ex instanceof R2dbcException r2dbcEx) {
            return POSTGRES_UNIQUE_VIOLATION.equals(r2dbcEx.getSqlState());
        }
        return ex.getCause() instanceof R2dbcException r2dbcEx
                && POSTGRES_UNIQUE_VIOLATION.equals(r2dbcEx.getSqlState());
    }
}