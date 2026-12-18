package co.com.pedidos.consumer;

import co.com.pedidos.consumer.dto.MovimientoStockRequest;
import co.com.pedidos.consumer.dto.ProductoDto;
import co.com.pedidos.model.pedido.NegocioPedidoException;
import co.com.pedidos.model.producto.Producto;
import co.com.pedidos.model.producto.gateways.ProductoGateway;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreakerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class TiendaRestConsumer implements ProductoGateway {

    private final WebClient webClient;
    private final ReactiveCircuitBreaker circuitBreaker;

    public TiendaRestConsumer(
            @Qualifier("loadBalancedWebClientBuilder") WebClient.Builder webClientBuilder,
            ReactiveCircuitBreakerFactory<?, ?> cbFactory,
            @Value("${adapter.restconsumer.url:http://TIENDA-API}") String tiendaBaseUrl) {
        this.webClient = webClientBuilder
                .baseUrl(tiendaBaseUrl)
                .build();
        this.circuitBreaker = cbFactory.create("tiendaApi");
    }

    @Override
    public Mono<Producto> obtenerPorId(Long id, String authHeader) {
        Mono<Producto> call = webClient.get()
                .uri("/api/productos/{id}", id)
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, resp ->
                        Mono.error(new NegocioPedidoException(
                                resp.statusCode().value(),
                                "No se pudo consultar el producto " + id + " (HTTP " + resp.statusCode().value() + ")"
                        )))
                .bodyToMono(ProductoDto.class)
                .map(ProductoDto::toDomain);

        return circuitBreaker.run(call, this::fallback);
    }

    @Override
    public Mono<Producto> descontarStock(Long id, Integer cantidad, String authHeader) {
        Mono<Producto> call = webClient.patch()
                .uri("/api/productos/{id}/descontar-stock", id)
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .bodyValue(new MovimientoStockRequest(cantidad))
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, resp ->
                        Mono.error(new NegocioPedidoException(
                                resp.statusCode().value(),
                                "Stock insuficiente o solicitud invalida para el producto " + id
                        )))
                .bodyToMono(ProductoDto.class)
                .map(ProductoDto::toDomain);

        return circuitBreaker.run(call, this::fallback);
    }

    private Mono<Producto> fallback(Throwable ex) {
        if (ex instanceof NegocioPedidoException negocio) {
            return Mono.error(negocio);
        }
        return Mono.error(new NegocioPedidoException(
                503,
                "TIENDA-API no esta disponible temporalmente. Intenta de nuevo en unos segundos."
        ));
    }
}
