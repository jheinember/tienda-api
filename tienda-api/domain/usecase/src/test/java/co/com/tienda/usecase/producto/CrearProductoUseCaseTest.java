package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.InvalidProductoException;
import co.com.tienda.model.exceptions.producto.ProductoDuplicadoException;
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

import static co.com.tienda.model.constants.BusinessErrorMessage.PRODUCTO_DUPLICADO;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CrearProductoUseCaseTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private CrearProductoUseCase crearProductoUseCase;

    @Test
    void deberiaCrearProductoExitosamente() {
        Producto guardado = new Producto(1L, "Laptop Gamer", Categoria.ELECTRONICA, new BigDecimal("1500.00"), 10, true);
        when(productoRepository.existePorNombre("Laptop Gamer")).thenReturn(Mono.just(false));
        when(productoRepository.guardar(any(Producto.class))).thenReturn(Mono.just(guardado));

        StepVerifier.create(crearProductoUseCase.ejecutar("Laptop Gamer", Categoria.ELECTRONICA, new BigDecimal("1500.00"), 10))
                .expectNextMatches(p -> p.getId().equals(1L) && p.getNombre().equals("Laptop Gamer"))
                .verifyComplete();

        verify(productoRepository).existePorNombre("Laptop Gamer");
        verify(productoRepository).guardar(any(Producto.class));
    }

    @Test
    void deberiaFallarCuandoNombreYaExiste() {
        when(productoRepository.existePorNombre("Laptop Gamer")).thenReturn(Mono.just(true));

        StepVerifier.create(crearProductoUseCase.ejecutar("Laptop Gamer", Categoria.ELECTRONICA, new BigDecimal("1500.00"), 10))
                .expectErrorMatches(ex -> ex instanceof ProductoDuplicadoException
                        && PRODUCTO_DUPLICADO.equals(ex.getMessage()))
                .verify();

        verify(productoRepository).existePorNombre("Laptop Gamer");
        verify(productoRepository, never()).guardar(any(Producto.class));
    }

    @Test
    void deberiaFallarCuandoPrecioEsInvalido() {
        StepVerifier.create(crearProductoUseCase.ejecutar("Laptop Gamer", Categoria.ELECTRONICA, BigDecimal.ZERO, 10))
                .expectError(InvalidProductoException.class)
                .verify();

        verifyNoInteractions(productoRepository);
    }
}