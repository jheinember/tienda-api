package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.ProductoNotFoundException;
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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EliminarProductoUseCaseTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private EliminarProductoUseCase eliminarProductoUseCase;

    @Test
    void deberiaDesactivarProductoExitosamente() {
        Producto producto = new Producto(1L, "Monitor", Categoria.ELECTRONICA, new BigDecimal("300.00"), 5, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(producto));
        when(productoRepository.guardar(any(Producto.class))).thenReturn(Mono.just(producto));

        StepVerifier.create(eliminarProductoUseCase.ejecutar(1L))
                .verifyComplete();

        assertFalse(producto.isActivo());
        verify(productoRepository).guardar(producto);
    }

    @Test
    void deberiaFallarSiProductoNoExiste() {
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.empty());

        StepVerifier.create(eliminarProductoUseCase.ejecutar(1L))
                .expectError(ProductoNotFoundException.class)
                .verify();

        verify(productoRepository, never()).guardar(any(Producto.class));
    }
}