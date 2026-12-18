package co.com.pedidos.api;

import co.com.pedidos.api.dto.CrearPedidoRequest;
import co.com.pedidos.model.pedido.NegocioPedidoException;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.usecase.crearpedido.CrearPedidoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final CrearPedidoUseCase crearPedidoUseCase;

    public PedidoController(CrearPedidoUseCase crearPedidoUseCase) {
        this.crearPedidoUseCase = crearPedidoUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Pedido> crear(
            @Valid @RequestBody CrearPedidoRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        return crearPedidoUseCase.ejecutar(
                request.productoId(),
                request.cantidad(),
                request.precioEsperado(),
                authHeader
        );
    }

    @ExceptionHandler(NegocioPedidoException.class)
    public ResponseEntity<Map<String, Object>> handleNegocio(NegocioPedidoException ex) {
        return ResponseEntity.status(ex.getStatusCode())
                .body(Map.of(
                        "status", ex.getStatusCode(),
                        "error", ex.getMessage(),
                        "timestamp", Instant.now().toString()
                ));
    }
}
