package co.com.pedidos.usecase.pedido;

import co.com.pedidos.model.pedido.EstadoPedido;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.PedidoItem;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListarPedidosUseCaseTest {

    private PedidoRepository pedidoRepository;
    private ListarPedidosUseCase useCase;

    @BeforeEach
    void setUp() {
        pedidoRepository = mock(PedidoRepository.class);
        useCase = new ListarPedidosUseCase(pedidoRepository);
    }

    @Test
    void listaTodosCuandoEmailEsNull() {
        Pedido p1 = construirPedido(1L, "uno@ejemplo.com");
        Pedido p2 = construirPedido(2L, "dos@ejemplo.com");
        when(pedidoRepository.listarTodos()).thenReturn(Flux.just(p1, p2));

        StepVerifier.create(useCase.ejecutar(null))
                .assertNext(p -> assertEquals(1L, p.getId()))
                .assertNext(p -> assertEquals(2L, p.getId()))
                .verifyComplete();

        verify(pedidoRepository).listarTodos();
        verify(pedidoRepository, never()).listarPorCliente(anyString());
    }

    @Test
    void listaTodosCuandoEmailEstaEnBlanco() {
        Pedido p1 = construirPedido(1L, "uno@ejemplo.com");
        when(pedidoRepository.listarTodos()).thenReturn(Flux.just(p1));

        StepVerifier.create(useCase.ejecutar("   "))
                .assertNext(p -> assertEquals(1L, p.getId()))
                .verifyComplete();

        verify(pedidoRepository).listarTodos();
        verify(pedidoRepository, never()).listarPorCliente(anyString());
    }

    @Test
    void listaPorClienteRecortandoEspacios() {
        Pedido p1 = construirPedido(3L, "cliente@ejemplo.com");
        when(pedidoRepository.listarPorCliente("cliente@ejemplo.com")).thenReturn(Flux.just(p1));

        StepVerifier.create(useCase.ejecutar("  cliente@ejemplo.com  "))
                .assertNext(p -> {
                    assertEquals(3L, p.getId());
                    assertEquals("cliente@ejemplo.com", p.getClienteEmail());
                })
                .verifyComplete();

        verify(pedidoRepository).listarPorCliente("cliente@ejemplo.com");
        verify(pedidoRepository, never()).listarTodos();
    }

    @Test
    void retornaFlujoVacioCuandoClienteNoTienePedidos() {
        when(pedidoRepository.listarPorCliente("vacio@ejemplo.com")).thenReturn(Flux.empty());

        StepVerifier.create(useCase.ejecutar("vacio@ejemplo.com"))
                .verifyComplete();

        verify(pedidoRepository).listarPorCliente("vacio@ejemplo.com");
    }

    private Pedido construirPedido(Long id, String email) {
        PedidoItem item = PedidoItem.reconstruir(id * 10, id, 100L, "Teclado", new BigDecimal("50.00"), 1, new BigDecimal("50.00"));
        LocalDateTime ahora = LocalDateTime.now();
        return Pedido.reconstruir(id, email, EstadoPedido.PENDIENTE, new BigDecimal("50.00"), List.of(item), ahora, ahora);
    }
}