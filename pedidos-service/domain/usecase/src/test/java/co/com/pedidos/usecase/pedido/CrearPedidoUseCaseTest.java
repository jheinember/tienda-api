package co.com.pedidos.usecase;

import co.com.pedidos.model.exceptions.pedido.InvalidPedidoException;
import co.com.pedidos.model.exceptions.pedido.ProductoNoEncontradoException;
import co.com.pedidos.model.exceptions.pedido.StockInsuficienteException;
import co.com.pedidos.model.pedido.EstadoPedido;
import co.com.pedidos.model.pedido.ItemPedidoSolicitud;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.PedidoItem;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import co.com.pedidos.model.pedido.gateways.ProductoGateway;
import co.com.pedidos.model.producto.ProductoInfo;
import co.com.pedidos.usecase.pedido.CrearPedidoUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CrearPedidoUseCaseTest {

    private PedidoRepository pedidoRepository;
    private ProductoGateway productoGateway;
    private CrearPedidoUseCase useCase;

    @BeforeEach
    void setUp() {
        pedidoRepository = mock(PedidoRepository.class);
        productoGateway = mock(ProductoGateway.class);
        useCase = new CrearPedidoUseCase(pedidoRepository, productoGateway);
    }

    @Test
    void creaPedidoYConsolidaItemsRepetidos() {
        ProductoInfo inicial = new ProductoInfo(1L, "Teclado Mecanico", new BigDecimal("45.50"), 10);

        when(productoGateway.obtenerPorId(1L)).thenReturn(Mono.just(inicial));
        when(productoGateway.descontarStock(1L, 3)).thenReturn(Mono.empty());
        when(pedidoRepository.guardar(any(Pedido.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        List<ItemPedidoSolicitud> items = List.of(
                new ItemPedidoSolicitud(1L, 2),
                new ItemPedidoSolicitud(1L, 1)
        );

        StepVerifier.create(useCase.ejecutar("cliente@ejemplo.com", items))
                .assertNext(pedido -> {
                    assertEquals("cliente@ejemplo.com", pedido.getClienteEmail());
                    assertEquals(EstadoPedido.PENDIENTE, pedido.getEstado());
                    assertEquals(new BigDecimal("136.50"), pedido.getTotal());
                    assertEquals(1, pedido.getItems().size());

                    PedidoItem item = pedido.getItems().get(0);
                    assertEquals(1L, item.getProductoId());
                    assertEquals("Teclado Mecanico", item.getNombreProducto());
                    assertEquals(new BigDecimal("45.50"), item.getPrecioUnitario());
                    assertEquals(3, item.getCantidad());
                    assertEquals(new BigDecimal("136.50"), item.getSubtotal());
                })
                .verifyComplete();

        verify(productoGateway).obtenerPorId(1L);
        verify(productoGateway).descontarStock(1L, 3);
        verify(pedidoRepository).guardar(any(Pedido.class));
        verify(productoGateway, never()).reponerStock(anyLong(), anyInt());
    }

    @Test
    void rechazaCuandoStockEsInsuficiente() {
        ProductoInfo inicial = new ProductoInfo(1L, "Teclado Mecanico", new BigDecimal("45.50"), 1);
        when(productoGateway.obtenerPorId(1L)).thenReturn(Mono.just(inicial));

        StepVerifier.create(useCase.ejecutar("cliente@ejemplo.com", List.of(new ItemPedidoSolicitud(1L, 3))))
                .expectError(StockInsuficienteException.class)
                .verify();

        verify(productoGateway, never()).descontarStock(anyLong(), anyInt());
        verify(pedidoRepository, never()).guardar(any(Pedido.class));
    }

    @Test
    void rechazaCuandoProductoNoExiste() {
        when(productoGateway.obtenerPorId(99L)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.ejecutar("cliente@ejemplo.com", List.of(new ItemPedidoSolicitud(99L, 1))))
                .expectError(ProductoNoEncontradoException.class)
                .verify();

        verify(productoGateway, never()).descontarStock(anyLong(), anyInt());
        verify(pedidoRepository, never()).guardar(any(Pedido.class));
    }

    @Test
    void reponeStockCuandoFallaElGuardado() {
        ProductoInfo inicial = new ProductoInfo(1L, "Teclado Mecanico", new BigDecimal("45.50"), 10);

        when(productoGateway.obtenerPorId(1L)).thenReturn(Mono.just(inicial));
        when(productoGateway.descontarStock(1L, 2)).thenReturn(Mono.empty());
        when(productoGateway.reponerStock(1L, 2)).thenReturn(Mono.empty());
        when(pedidoRepository.guardar(any(Pedido.class)))
                .thenReturn(Mono.error(new RuntimeException("Fallo al guardar")));

        StepVerifier.create(useCase.ejecutar("cliente@ejemplo.com", List.of(new ItemPedidoSolicitud(1L, 2))))
                .expectError(RuntimeException.class)
                .verify();

        verify(productoGateway).descontarStock(1L, 2);
        verify(productoGateway).reponerStock(1L, 2);
    }

    @Test
    void rechazaCuandoEmailEstaVacio() {
        StepVerifier.create(useCase.ejecutar("   ", List.of(new ItemPedidoSolicitud(1L, 1))))
                .expectError(InvalidPedidoException.class)
                .verify();

        verify(productoGateway, never()).obtenerPorId(anyLong());
    }

    @Test
    void rechazaCuandoNoHayItems() {
        StepVerifier.create(useCase.ejecutar("cliente@ejemplo.com", List.of()))
                .expectError(InvalidPedidoException.class)
                .verify();

        verify(productoGateway, never()).obtenerPorId(anyLong());
    }
}