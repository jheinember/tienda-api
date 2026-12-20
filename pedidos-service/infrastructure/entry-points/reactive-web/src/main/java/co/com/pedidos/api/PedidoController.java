package co.com.pedidos.api;

import co.com.pedidos.api.dto.ActualizarEstadoRequest;
import co.com.pedidos.api.dto.CrearPedidoRequest;
import co.com.pedidos.api.dto.PedidoResponse;
import co.com.pedidos.api.mapper.PedidoMapper;
import co.com.pedidos.model.pedido.EstadoPedido;
import co.com.pedidos.usecase.pedido.ActualizarEstadoPedidoUseCase;
import co.com.pedidos.usecase.pedido.CrearPedidoUseCase;
import co.com.pedidos.usecase.pedido.ListarPedidosUseCase;
import co.com.pedidos.usecase.pedido.ObtenerPedidoUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final CrearPedidoUseCase crearPedidoUseCase;
    private final ObtenerPedidoUseCase obtenerPedidoUseCase;
    private final ListarPedidosUseCase listarPedidosUseCase;
    private final ActualizarEstadoPedidoUseCase actualizarEstadoPedidoUseCase;
    private final PedidoMapper mapper;

    public PedidoController(CrearPedidoUseCase crearPedidoUseCase,
                            ObtenerPedidoUseCase obtenerPedidoUseCase,
                            ListarPedidosUseCase listarPedidosUseCase,
                            ActualizarEstadoPedidoUseCase actualizarEstadoPedidoUseCase,
                            PedidoMapper mapper) {
        this.crearPedidoUseCase = crearPedidoUseCase;
        this.obtenerPedidoUseCase = obtenerPedidoUseCase;
        this.listarPedidosUseCase = listarPedidosUseCase;
        this.actualizarEstadoPedidoUseCase = actualizarEstadoPedidoUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public Mono<ResponseEntity<PedidoResponse>> crear(@Valid @RequestBody CrearPedidoRequest request) {
        return crearPedidoUseCase.ejecutar(request.clienteEmail(), mapper.toSolicitudes(request.items()))
                .map(mapper::toResponse)
                .map(response -> ResponseEntity
                        .created(URI.create("/api/pedidos/" + response.id()))
                        .body(response));
    }

    @GetMapping("/{id}")
    public Mono<PedidoResponse> obtenerPorId(@PathVariable Long id) {
        return obtenerPedidoUseCase.ejecutar(id)
                .map(mapper::toResponse);
    }

    @GetMapping
    public Flux<PedidoResponse> listar(@RequestParam(required = false) String clienteEmail) {
        return listarPedidosUseCase.ejecutar(clienteEmail)
                .map(mapper::toResponse);
    }

    @PatchMapping("/{id}/estado")
    public Mono<PedidoResponse> actualizarEstado(@PathVariable Long id,
                                                 @Valid @RequestBody ActualizarEstadoRequest request) {
        return actualizarEstadoPedidoUseCase.ejecutar(id, request.estado())
                .map(mapper::toResponse);
    }

    @PatchMapping("/{id}/cancelar")
    public Mono<PedidoResponse> cancelar(@PathVariable Long id) {
        return actualizarEstadoPedidoUseCase.ejecutar(id, EstadoPedido.CANCELADO)
                .map(mapper::toResponse);
    }
}