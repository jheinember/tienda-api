package co.com.pedidos.usecase.crearpedido;

import co.com.pedidos.model.pedido.NegocioPedidoException;
import co.com.pedidos.model.producto.Producto;
import co.com.pedidos.model.producto.gateways.ProductoGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CrearPedidoUseCaseTest {

    private ProductoGateway productoGateway;
    private CrearPedidoUseCase useCase;

    @BeforeEach
    void setUp() {
        productoGateway = mock(ProductoGateway.class);
        useCase = new CrearPedidoUseCase(productoGateway);
    }

    @Test
    void creaPedidoCuandoPrecioYStockSonValidos() {
        Producto inicial = new Producto(1L, "Teclado Mecanico", "ELECTRONICA", new BigDecimal("45.50"), 10);
        Producto actualizado = new Producto(1L, "Teclado Mecanico", "ELECTRONICA", new BigDecimal("45.50"), 8);

        when(productoGateway.obtenerPorId(1L, "Bearer token")).thenReturn(Mono.just(inicial));
        when(productoGateway.descontarStock(1L, 2, "Bearer token")).thenReturn(Mono.just(actualizado));

        StepVerifier.create(useCase.ejecutar(1L, 2, new BigDecimal("45.50"), "Bearer token"))
                .assertNext(pedido -> {
                    assertEquals(1L, pedido.productoId());
                    assertEquals(new BigDecimal("91.00"), pedido.total());
                    assertEquals(8, pedido.stockRestante());
                    assertEquals("CONFIRMADO", pedido.estado());
                })
                .verifyComplete();
    }

    @Test
    void rechazaCon409CuandoPrecioNoCoincide() {
        Producto inicial = new Producto(1L, "Teclado Mecanico", "ELECTRONICA", new BigDecimal("45.50"), 10);
        when(productoGateway.obtenerPorId(1L, "Bearer token")).thenReturn(Mono.just(inicial));

        StepVerifier.create(useCase.ejecutar(1L, 2, new BigDecimal("10.00"), "Bearer token"))
                .expectErrorMatches(ex -> ex instanceof NegocioPedidoException e && e.getStatusCode() == 409)
                .verify();

        verify(productoGateway, never()).descontarStock(1L, 2, "Bearer token");
    }

    @Test
    void rechazaCon409CuandoStockEsInsuficiente() {
        Producto inicial = new Producto(1L, "Teclado Mecanico", "ELECTRONICA", new BigDecimal("45.50"), 1);
        when(productoGateway.obtenerPorId(1L, "Bearer token")).thenReturn(Mono.just(inicial));

        StepVerifier.create(useCase.ejecutar(1L, 3, new BigDecimal("45.50"), "Bearer token"))
                .expectErrorMatches(ex -> ex instanceof NegocioPedidoException e && e.getStatusCode() == 409)
                .verify();

        verify(productoGateway, never()).descontarStock(1L, 3, "Bearer token");
    }
}
