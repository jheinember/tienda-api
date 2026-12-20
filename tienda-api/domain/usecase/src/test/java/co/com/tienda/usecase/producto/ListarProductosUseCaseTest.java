package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.InvalidProductoException;
import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListarProductosUseCaseTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ListarProductosUseCase listarProductosUseCase;

    @Test
    void deberiaFiltrarPorCategoriaYPrecioMaximo() {
        Producto p1 = new Producto(1L, "Silla", Categoria.HOGAR, new BigDecimal("120.00"), 5, true);
        Producto p2 = new Producto(2L, "Mesa", Categoria.HOGAR, new BigDecimal("350.00"), 2, true);
        when(productoRepository.listarActivos()).thenReturn(Flux.just(p1, p2));

        StepVerifier.create(listarProductosUseCase.listar(Categoria.HOGAR, new BigDecimal("200.00")))
                .expectNext(p1)
                .verifyComplete();
    }

    @Test
    void deberiaListarTodosLosActivosSinFiltros() {
        Producto p1 = new Producto(1L, "Silla", Categoria.HOGAR, new BigDecimal("120.00"), 5, true);
        Producto p2 = new Producto(2L, "Teclado", Categoria.ELECTRONICA, new BigDecimal("80.00"), 10, true);
        when(productoRepository.listarActivos()).thenReturn(Flux.just(p1, p2));

        StepVerifier.create(listarProductosUseCase.listar(null, null))
                .expectNext(p1, p2)
                .verifyComplete();
    }

    @Test
    void deberiaFallarConInvalidProductoExceptionSiPrecioMaxEsCero() {
        StepVerifier.create(listarProductosUseCase.listar(null, BigDecimal.ZERO))
                .expectError(InvalidProductoException.class)
                .verify();

        verifyNoInteractions(productoRepository);
    }

    @Test
    void deberiaFallarConInvalidProductoExceptionSiPrecioMaxEsNegativo() {
        StepVerifier.create(listarProductosUseCase.listar(null, new BigDecimal("-10.00")))
                .expectError(InvalidProductoException.class)
                .verify();

        verifyNoInteractions(productoRepository);
    }
}