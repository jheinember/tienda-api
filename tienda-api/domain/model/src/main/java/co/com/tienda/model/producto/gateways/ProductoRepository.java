package co.com.tienda.model.producto.gateways;

import co.com.tienda.model.producto.Producto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * GATEWAY (puerto) REACTIVO del dominio.
 *
 * ENTREVISTA - Abstracción (pilar de la POO) y Principio D de SOLID (Inversión de dependencias):
 *    El caso de uso depende de ESTA interfaz, no de R2DBC ni de PostgreSQL.
 *    Quien la implementa de verdad es ProductoRepositoryAdapter (en infrastructure/driven-adapters).
 *
 * ENTREVISTA - Mono vs Flux:
 *    Mono<T> = 0 o 1 elemento en el futuro  (buscar por id: puede no existir -> Mono vacío)
 *    Flux<T> = 0 a N elementos en el futuro  (listar)
 */
public interface ProductoRepository {

    Mono<Producto> guardar(Producto producto);

    Mono<Producto> buscarPorId(Long id);

    Flux<Producto> listarActivos();

    Mono<Boolean> existePorNombre(String nombre);
}