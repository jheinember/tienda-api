package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.ProductoNotFoundException;
import co.com.tienda.model.exceptions.producto.StockInsuficienteException;
import co.com.tienda.model.notificacion.gateways.NotificacionGateway;
import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GestionarStockUseCaseTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private NotificacionGateway notificacionGateway;

    @InjectMocks
    private GestionarStockUseCase gestionarStockUseCase;

    @Test
    void deberiaDescontarStockYNotificarSiQuedaBajoUmbral() {
        Producto producto = new Producto(1L, "Auriculares", Categoria.ELECTRONICA, new BigDecimal("50.00"), 7, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(producto));
        when(productoRepository.guardar(any(Producto.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
        when(notificacionGateway.notificarStockBajo(any(Producto.class))).thenReturn(Mono.empty());

        StepVerifier.create(gestionarStockUseCase.descontar(1L, 3))
                .expectNextMatches(p -> p.getStock() == 4)
                .verifyComplete();

        verify(notificacionGateway).notificarStockBajo(producto);
    }

    @Test
    void deberiaDescontarStockSinNotificarSiQuedaSobreUmbral() {
        Producto producto = new Producto(1L, "Auriculares", Categoria.ELECTRONICA, new BigDecimal("50.00"), 10, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(producto));
        when(productoRepository.guardar(any(Producto.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(gestionarStockUseCase.descontar(1L, 3))
                .expectNextMatches(p -> p.getStock() == 7)
                .verifyComplete();

        verifyNoInteractions(notificacionGateway);
    }

    @Test
    void deberiaLanzarStockInsuficienteExceptionCuandoNoAlcanza() {
        Producto producto = new Producto(1L, "Auriculares", Categoria.ELECTRONICA, new BigDecimal("50.00"), 2, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(producto));

        StepVerifier.create(gestionarStockUseCase.descontar(1L, 5))
                .expectError(StockInsuficienteException.class)
                .verify();

        verify(productoRepository, never()).guardar(any(Producto.class));
        verifyNoInteractions(notificacionGateway);
    }

    @Test
    void deberiaLanzarProductoNotFoundExceptionAlDescontarSiNoExiste() {
        when(productoRepository.buscarPorId(99L)).thenReturn(Mono.empty());

        StepVerifier.create(gestionarStockUseCase.descontar(99L, 3))
                .expectError(ProductoNotFoundException.class)
                .verify();

        verify(productoRepository, never()).guardar(any(Producto.class));
        verifyNoInteractions(notificacionGateway);
    }

    @Test
    void deberiaReponerStockExitosamente() {
        Producto producto = new Producto(1L, "Auriculares", Categoria.ELECTRONICA, new BigDecimal("50.00"), 5, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(producto));
        when(productoRepository.guardar(any(Producto.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(gestionarStockUseCase.reponer(1L, 10))
                .expectNextMatches(p -> p.getStock() == 15)
                .verifyComplete();

        verify(productoRepository).guardar(producto);
        verifyNoInteractions(notificacionGateway);
    }

    @Test
    void deberiaLanzarProductoNotFoundExceptionAlReponerSiNoExiste() {
        when(productoRepository.buscarPorId(99L)).thenReturn(Mono.empty());

        StepVerifier.create(gestionarStockUseCase.reponer(99L, 10))
                .expectError(ProductoNotFoundException.class)
                .verify();

        verify(productoRepository, never()).guardar(any(Producto.class));
        verifyNoInteractions(notificacionGateway);
    }
}