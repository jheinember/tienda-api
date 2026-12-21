package co.com.pedidos.usecase.pedido;

import co.com.pedidos.model.exceptions.pedido.EstadoPedidoInvalidoException;
import co.com.pedidos.model.exceptions.pedido.InvalidPedidoException;
import co.com.pedidos.model.exceptions.pedido.PedidoNotFoundException;
import co.com.pedidos.model.pedido.EstadoPedido;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.PedidoCanceladoEvent;
import co.com.pedidos.model.pedido.PedidoItem;
import co.com.pedidos.model.pedido.gateways.PedidoEventPublisher;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ActualizarEstadoPedidoUseCaseTest {

    private PedidoRepository pedidoRepository;
    private PedidoEventPublisher eventPublisher;
    private ActualizarEstadoPedidoUseCase useCase;

    @BeforeEach
    void setUp() {
        pedidoRepository = mock(PedidoRepository.class);
        eventPublisher = mock(PedidoEventPublisher.class);
        when(eventPublisher.publicarCancelacion(any(PedidoCanceladoEvent.class))).thenReturn(Mono.empty());
        useCase = new ActualizarEstadoPedidoUseCase(pedidoRepository, eventPublisher);
    }

    @Test
    void actualizaEstadoSinPublicarEventoCuandoNoEsCancelado() {
        PedidoItem item = PedidoItem.reconstruir(10L, 1L, 100L, "Teclado", new BigDecimal("50.00"), 2, new BigDecimal("100.00"));
        Pedido pendiente = construirPedido(1L, EstadoPedido.PENDIENTE, List.of(item));

        when(pedidoRepository.buscarPorId(1L)).thenReturn(Mono.just(pendiente));
        when(pedidoRepository.actualizarEstado(any(Pedido.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.ejecutar(1L, EstadoPedido.CONFIRMADO))
                .assertNext(actualizado -> {
                    assertEquals(1L, actualizado.getId());
                    assertEquals(EstadoPedido.CONFIRMADO, actualizado.getEstado());
                    assertEquals(new BigDecimal("100.00"), actualizado.getTotal());
                })
                .verifyComplete();

        verify(pedidoRepository).actualizarEstado(argThat(p -> p.getEstado() == EstadoPedido.CONFIRMADO));
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void publicaEventoCancelacionConTodosLosItemsAlCancelarPedido() {
        PedidoItem item1 = PedidoItem.reconstruir(10L, 1L, 100L, "Teclado", new BigDecimal("50.00"), 2, new BigDecimal("100.00"));
        PedidoItem item2 = PedidoItem.reconstruir(11L, 1L, 200L, "Mouse", new BigDecimal("25.00"), 3, new BigDecimal("75.00"));
        Pedido confirmado = construirPedido(1L, EstadoPedido.CONFIRMADO, List.of(item1, item2));

        when(pedidoRepository.buscarPorId(1L)).thenReturn(Mono.just(confirmado));
        when(pedidoRepository.actualizarEstado(any(Pedido.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        StepVerifier.create(useCase.ejecutar(1L, EstadoPedido.CANCELADO))
                .assertNext(actualizado -> assertEquals(EstadoPedido.CANCELADO, actualizado.getEstado()))
                .verifyComplete();

        verify(pedidoRepository).actualizarEstado(argThat(p -> p.getEstado() == EstadoPedido.CANCELADO));
        verify(eventPublisher).publicarCancelacion(argThat(evento ->
                evento.pedidoId().equals(1L)
                        && evento.items().size() == 2
                        && evento.items().get(0).productoId().equals(100L)
                        && evento.items().get(0).cantidad().equals(2)
                        && evento.items().get(1).productoId().equals(200L)
                        && evento.items().get(1).cantidad().equals(3)
        ));
    }

    @Test
    void propagaErrorSiFallaPublicacionEnKafka() {
        PedidoItem item = PedidoItem.reconstruir(10L, 1L, 100L, "Teclado", new BigDecimal("50.00"), 2, new BigDecimal("100.00"));
        Pedido pendiente = construirPedido(1L, EstadoPedido.PENDIENTE, List.of(item));

        when(pedidoRepository.buscarPorId(1L)).thenReturn(Mono.just(pendiente));
        when(pedidoRepository.actualizarEstado(any(Pedido.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(eventPublisher.publicarCancelacion(any(PedidoCanceladoEvent.class)))
                .thenReturn(Mono.error(new RuntimeException("Kafka no disponible")));

        StepVerifier.create(useCase.ejecutar(1L, EstadoPedido.CANCELADO))
                .expectError(RuntimeException.class)
                .verify();

        verify(eventPublisher).publicarCancelacion(any(PedidoCanceladoEvent.class));
    }

    @Test
    void lanzaPedidoNotFoundExceptionCuandoPedidoNoExiste() {
        when(pedidoRepository.buscarPorId(99L)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.ejecutar(99L, EstadoPedido.CONFIRMADO))
                .expectErrorMatches(ex -> ex instanceof PedidoNotFoundException
                        && ex.getMessage().contains("99"))
                .verify();

        verify(pedidoRepository, never()).actualizarEstado(any(Pedido.class));
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void lanzaEstadoPedidoInvalidoExceptionCuandoTransicionNoEsPermitida() {
        PedidoItem item = PedidoItem.reconstruir(10L, 1L, 100L, "Teclado", new BigDecimal("50.00"), 1, new BigDecimal("50.00"));
        Pedido entregado = construirPedido(1L, EstadoPedido.ENTREGADO, List.of(item));

        when(pedidoRepository.buscarPorId(1L)).thenReturn(Mono.just(entregado));

        StepVerifier.create(useCase.ejecutar(1L, EstadoPedido.CANCELADO))
                .expectError(EstadoPedidoInvalidoException.class)
                .verify();

        verify(pedidoRepository, never()).actualizarEstado(any(Pedido.class));
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void lanzaInvalidPedidoExceptionCuandoNuevoEstadoEsNull() {
        PedidoItem item = PedidoItem.reconstruir(10L, 1L, 100L, "Teclado", new BigDecimal("50.00"), 1, new BigDecimal("50.00"));
        Pedido pendiente = construirPedido(1L, EstadoPedido.PENDIENTE, List.of(item));

        when(pedidoRepository.buscarPorId(1L)).thenReturn(Mono.just(pendiente));

        StepVerifier.create(useCase.ejecutar(1L, null))
                .expectError(InvalidPedidoException.class)
                .verify();

        verify(pedidoRepository, never()).actualizarEstado(any(Pedido.class));
        verifyNoInteractions(eventPublisher);
    }

    private Pedido construirPedido(Long id, EstadoPedido estado, List<PedidoItem> items) {
        BigDecimal total = items.stream()
                .map(PedidoItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDateTime ahora = LocalDateTime.now();
        return Pedido.reconstruir(id, "cliente@ejemplo.com", estado, total, items, ahora, ahora);
    }
}