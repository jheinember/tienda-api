package co.com.pedidos.usecase.pedido;

import co.com.pedidos.model.exceptions.pedido.EstadoPedidoInvalidoException;
import co.com.pedidos.model.exceptions.pedido.InvalidPedidoException;
import co.com.pedidos.model.exceptions.pedido.PedidoNotFoundException;
import co.com.pedidos.model.pedido.EstadoPedido;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.PedidoItem;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import co.com.pedidos.model.pedido.gateways.ProductoGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ActualizarEstadoPedidoUseCaseTest {

    private PedidoRepository pedidoRepository;
    private ProductoGateway productoGateway;
    private ActualizarEstadoPedidoUseCase useCase;

    @BeforeEach
    void setUp() {
        pedidoRepository = mock(PedidoRepository.class);
        productoGateway = mock(ProductoGateway.class);
        useCase = new ActualizarEstadoPedidoUseCase(pedidoRepository, productoGateway);
    }

    @Test
    void actualizaEstadoSinReponerStockCuandoNoEsCancelado() {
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
        verify(productoGateway, never()).reponerStock(anyLong(), anyInt());
    }

    @Test
    void reponeStockDeTodosLosItemsAlCancelarPedido() {
        PedidoItem item1 = PedidoItem.reconstruir(10L, 1L, 100L, "Teclado", new BigDecimal("50.00"), 2, new BigDecimal("100.00"));
        PedidoItem item2 = PedidoItem.reconstruir(11L, 1L, 200L, "Mouse", new BigDecimal("25.00"), 3, new BigDecimal("75.00"));
        Pedido confirmado = construirPedido(1L, EstadoPedido.CONFIRMADO, List.of(item1, item2));

        when(pedidoRepository.buscarPorId(1L)).thenReturn(Mono.just(confirmado));
        when(pedidoRepository.actualizarEstado(any(Pedido.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(productoGateway.reponerStock(100L, 2)).thenReturn(Mono.empty());
        when(productoGateway.reponerStock(200L, 3)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.ejecutar(1L, EstadoPedido.CANCELADO))
                .assertNext(actualizado -> assertEquals(EstadoPedido.CANCELADO, actualizado.getEstado()))
                .verifyComplete();

        verify(pedidoRepository).actualizarEstado(argThat(p -> p.getEstado() == EstadoPedido.CANCELADO));
        verify(productoGateway).reponerStock(100L, 2);
        verify(productoGateway).reponerStock(200L, 3);
    }

    @Test
    void conservaEstadoCanceladoAunqueFalleReposicionDeStock() {
        PedidoItem item = PedidoItem.reconstruir(10L, 1L, 100L, "Teclado", new BigDecimal("50.00"), 2, new BigDecimal("100.00"));
        Pedido pendiente = construirPedido(1L, EstadoPedido.PENDIENTE, List.of(item));

        when(pedidoRepository.buscarPorId(1L)).thenReturn(Mono.just(pendiente));
        when(pedidoRepository.actualizarEstado(any(Pedido.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(productoGateway.reponerStock(100L, 2))
                .thenReturn(Mono.error(new RuntimeException("tienda-api no disponible")));

        StepVerifier.create(useCase.ejecutar(1L, EstadoPedido.CANCELADO))
                .assertNext(actualizado -> assertEquals(EstadoPedido.CANCELADO, actualizado.getEstado()))
                .verifyComplete();

        verify(productoGateway).reponerStock(100L, 2);
    }

    @Test
    void lanzaPedidoNotFoundExceptionCuandoPedidoNoExiste() {
        when(pedidoRepository.buscarPorId(99L)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.ejecutar(99L, EstadoPedido.CONFIRMADO))
                .expectErrorMatches(ex -> ex instanceof PedidoNotFoundException
                        && ex.getMessage().contains("99"))
                .verify();

        verify(pedidoRepository, never()).actualizarEstado(any(Pedido.class));
        verify(productoGateway, never()).reponerStock(anyLong(), anyInt());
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
        verify(productoGateway, never()).reponerStock(anyLong(), anyInt());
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
        verify(productoGateway, never()).reponerStock(anyLong(), anyInt());
    }

    private Pedido construirPedido(Long id, EstadoPedido estado, List<PedidoItem> items) {
        BigDecimal total = items.stream()
                .map(PedidoItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDateTime ahora = LocalDateTime.now();
        return Pedido.reconstruir(id, "cliente@ejemplo.com", estado, total, items, ahora, ahora);
    }
}