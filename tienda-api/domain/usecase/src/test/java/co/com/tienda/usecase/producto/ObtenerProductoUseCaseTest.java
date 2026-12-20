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

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ObtenerProductoUseCaseTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ObtenerProductoUseCase obtenerProductoUseCase;

    @Test
    void deberiaObtenerProductoPorId() {
        Producto producto = new Producto(1L, "Teclado", Categoria.ELECTRONICA, new BigDecimal("80.00"), 15, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(producto));

        StepVerifier.create(obtenerProductoUseCase.ejecutar(1L))
                .expectNext(producto)
                .verifyComplete();
    }

    @Test
    void deberiaLanzarProductoNotFoundExceptionSiNoExiste() {
        when(productoRepository.buscarPorId(99L)).thenReturn(Mono.empty());

        StepVerifier.create(obtenerProductoUseCase.ejecutar(99L))
                .expectError(ProductoNotFoundException.class)
                .verify();
    }

    @Test
    void deberiaLanzarProductoNotFoundExceptionSiIdEsNulo() {
        StepVerifier.create(obtenerProductoUseCase.ejecutar(null))
                .expectError(ProductoNotFoundException.class)
                .verify();

        verifyNoInteractions(productoRepository);
    }
}