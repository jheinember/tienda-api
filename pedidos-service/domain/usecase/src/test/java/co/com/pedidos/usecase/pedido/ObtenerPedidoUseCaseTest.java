package co.com.pedidos.usecase.pedido;

import co.com.pedidos.model.exceptions.pedido.PedidoNotFoundException;
import co.com.pedidos.model.pedido.EstadoPedido;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.PedidoItem;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ObtenerPedidoUseCaseTest {

    private PedidoRepository pedidoRepository;
    private ObtenerPedidoUseCase useCase;

    @BeforeEach
    void setUp() {
        pedidoRepository = mock(PedidoRepository.class);
        useCase = new ObtenerPedidoUseCase(pedidoRepository);
    }

    @Test
    void retornaPedidoCuandoExiste() {
        PedidoItem item = PedidoItem.reconstruir(10L, 1L, 100L, "Teclado", new BigDecimal("45.50"), 2, new BigDecimal("91.00"));
        LocalDateTime ahora = LocalDateTime.now();
        Pedido pedido = Pedido.reconstruir(1L, "cliente@ejemplo.com", EstadoPedido.CONFIRMADO,
                new BigDecimal("91.00"), List.of(item), ahora, ahora);

        when(pedidoRepository.buscarPorId(1L)).thenReturn(Mono.just(pedido));

        StepVerifier.create(useCase.ejecutar(1L))
                .assertNext(encontrado -> {
                    assertEquals(1L, encontrado.getId());
                    assertEquals("cliente@ejemplo.com", encontrado.getClienteEmail());
                    assertEquals(EstadoPedido.CONFIRMADO, encontrado.getEstado());
                    assertEquals(new BigDecimal("91.00"), encontrado.getTotal());
                    assertEquals(1, encontrado.getItems().size());
                })
                .verifyComplete();

        verify(pedidoRepository).buscarPorId(1L);
    }

    @Test
    void lanzaPedidoNotFoundExceptionCuandoNoExiste() {
        when(pedidoRepository.buscarPorId(99L)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.ejecutar(99L))
                .expectErrorMatches(ex -> ex instanceof PedidoNotFoundException
                        && ex.getMessage().contains("99"))
                .verify();

        verify(pedidoRepository).buscarPorId(99L);
    }
}