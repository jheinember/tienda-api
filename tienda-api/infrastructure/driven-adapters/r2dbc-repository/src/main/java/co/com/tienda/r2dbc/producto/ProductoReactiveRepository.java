package co.com.tienda.r2dbc.producto;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * Repositorio de Spring Data R2DBC. Spring genera la implementación a partir del
 * NOMBRE de los métodos (findByActivoTrue -> WHERE activo = true), igual que en JPA.
 *
 * TODO MISIÓN 4.4: agrega una consulta con @Query (SQL nativo, R2DBC no tiene JPQL)
 *      que use una SUBCONSULTA, por ejemplo: productos que nunca aparecen en ningún pedido.
 */
public interface ProductoReactiveRepository extends ReactiveCrudRepository<ProductoData, Long> {

    Flux<ProductoData> findByActivoTrue();
}
