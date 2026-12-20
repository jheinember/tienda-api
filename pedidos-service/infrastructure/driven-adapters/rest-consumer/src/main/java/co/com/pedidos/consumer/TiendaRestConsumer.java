package co.com.pedidos.consumer;

import co.com.pedidos.consumer.dto.ErrorExternoDto;
import co.com.pedidos.consumer.dto.ProductoResponseDto;
import co.com.pedidos.consumer.dto.StockRequestDto;
import co.com.pedidos.consumer.mapper.ProductoClientMapper;
import co.com.pedidos.model.constants.BusinessErrorMessage;
import co.com.pedidos.model.exceptions.BusinessException;
import co.com.pedidos.model.exceptions.ConflictException;
import co.com.pedidos.model.exceptions.NotFoundException;
import co.com.pedidos.model.exceptions.ServicioNoDisponibleException;
import co.com.pedidos.model.exceptions.TechnicalException;
import co.com.pedidos.model.exceptions.pedido.ProductoNoEncontradoException;
import co.com.pedidos.model.exceptions.pedido.StockInsuficienteException;
import co.com.pedidos.model.pedido.gateways.ProductoGateway;
import co.com.pedidos.model.producto.ProductoInfo;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;

import java.util.concurrent.TimeoutException;

@Component
public class TiendaRestConsumer implements ProductoGateway {

    private final WebClient webClient;
    private final ReactiveCircuitBreaker circuitBreaker;
    private final ProductoClientMapper mapper;

    public TiendaRestConsumer(
            @Qualifier("loadBalancedWebClientBuilder") WebClient.Builder webClientBuilder,
            ReactiveCircuitBreakerFactory<?, ?> cbFactory,
            ProductoClientMapper mapper,
            @Value("${app.clients.tienda-api.base-url:http://TIENDA-API}") String tiendaBaseUrl) {
        this.webClient = webClientBuilder
                .baseUrl(tiendaBaseUrl)
                .build();
        this.circuitBreaker = cbFactory.create("tiendaApi");
        this.mapper = mapper;
    }

    @Override
    public Mono<ProductoInfo> obtenerPorId(Long productoId) {
        Mono<ProductoInfo> call = webClient.get()
                .uri("/api/productos/{id}", productoId)
                .retrieve()
                .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(),
                        response -> leerMensajeError(response)
                                .flatMap(msg -> Mono.error(new ProductoNoEncontradoException(msg))))
                .onStatus(HttpStatusCode::is5xxServerError,
                        response -> leerMensajeError(response)
                                .flatMap(msg -> Mono.error(new ServicioNoDisponibleException(
                                        BusinessErrorMessage.ERROR_COMUNICACION_PRODUCTOS + ": " + msg))))
                .onStatus(HttpStatusCode::isError,
                        response -> leerMensajeError(response)
                                .flatMap(msg -> Mono.error(new TechnicalException(
                                        BusinessErrorMessage.ERROR_COMUNICACION_PRODUCTOS + ": " + msg))))
                .bodyToMono(ProductoResponseDto.class)
                .map(mapper::toDomain);

        return circuitBreaker.run(call, this::fallbackProducto);
    }

    @Override
    public Mono<Void> descontarStock(Long productoId, Integer cantidad) {
        Mono<Void> call = webClient.patch()
                .uri("/api/productos/{id}/descontar-stock", productoId)
                .bodyValue(new StockRequestDto(cantidad))
                .retrieve()
                .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(),
                        response -> leerMensajeError(response)
                                .flatMap(msg -> Mono.error(new ProductoNoEncontradoException(msg))))
                .onStatus(status -> status.value() == HttpStatus.BAD_REQUEST.value(),
                        response -> leerMensajeError(response)
                                .flatMap(msg -> Mono.error(new StockInsuficienteException(msg))))
                .onStatus(HttpStatusCode::is5xxServerError,
                        response -> leerMensajeError(response)
                                .flatMap(msg -> Mono.error(new ServicioNoDisponibleException(
                                        BusinessErrorMessage.ERROR_COMUNICACION_PRODUCTOS + ": " + msg))))
                .onStatus(HttpStatusCode::isError,
                        response -> leerMensajeError(response)
                                .flatMap(msg -> Mono.error(new TechnicalException(
                                        BusinessErrorMessage.ERROR_COMUNICACION_PRODUCTOS + ": " + msg))))
                .toBodilessEntity()
                .then();

        return circuitBreaker.run(call, this::fallbackVoid);
    }

    @Override
    public Mono<Void> reponerStock(Long productoId, Integer cantidad) {
        Mono<Void> call = webClient.patch()
                .uri("/api/productos/{id}/reponer-stock", productoId)
                .bodyValue(new StockRequestDto(cantidad))
                .retrieve()
                .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(),
                        response -> leerMensajeError(response)
                                .flatMap(msg -> Mono.error(new ProductoNoEncontradoException(msg))))
                .onStatus(HttpStatusCode::is5xxServerError,
                        response -> leerMensajeError(response)
                                .flatMap(msg -> Mono.error(new ServicioNoDisponibleException(
                                        BusinessErrorMessage.ERROR_COMUNICACION_PRODUCTOS + ": " + msg))))
                .onStatus(HttpStatusCode::isError,
                        response -> leerMensajeError(response)
                                .flatMap(msg -> Mono.error(new TechnicalException(
                                        BusinessErrorMessage.ERROR_COMUNICACION_PRODUCTOS + ": " + msg))))
                .toBodilessEntity()
                .then();

        return circuitBreaker.run(call, this::fallbackVoid);
    }

    private Mono<ProductoInfo> fallbackProducto(Throwable ex) {
        return Mono.error(traducirErrorFallback(ex));
    }

    private Mono<Void> fallbackVoid(Throwable ex) {
        return Mono.error(traducirErrorFallback(ex));
    }

    private Throwable traducirErrorFallback(Throwable ex) {
        if (ex instanceof BusinessException
                || ex instanceof NotFoundException
                || ex instanceof ConflictException
                || ex instanceof TechnicalException) {
            return ex;
        }
        if (ex instanceof CallNotPermittedException
                || ex instanceof WebClientRequestException
                || ex instanceof TimeoutException) {
            return new ServicioNoDisponibleException(BusinessErrorMessage.ERROR_COMUNICACION_PRODUCTOS, ex);
        }
        return new TechnicalException(BusinessErrorMessage.ERROR_COMUNICACION_PRODUCTOS, ex);
    }

    private Mono<String> leerMensajeError(ClientResponse response) {
        return response.bodyToMono(ErrorExternoDto.class)
                .map(dto -> dto.message() != null && !dto.message().isBlank()
                        ? dto.message()
                        : "Error HTTP " + response.statusCode().value())
                .defaultIfEmpty("Error HTTP " + response.statusCode().value())
                .onErrorReturn("Error HTTP " + response.statusCode().value());
    }
}