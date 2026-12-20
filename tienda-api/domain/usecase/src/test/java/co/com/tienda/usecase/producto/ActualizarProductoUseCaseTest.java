package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.InvalidProductoException;
import co.com.tienda.model.exceptions.producto.ProductoDuplicadoException;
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

import static co.com.tienda.model.constants.BusinessErrorMessage.PRODUCTO_DUPLICADO;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ActualizarProductoUseCaseTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ActualizarProductoUseCase actualizarProductoUseCase;

    @Test
    void deberiaActualizarProductoExitosamente() {
        Producto existente = new Producto(1L, "Mouse", Categoria.ELECTRONICA, new BigDecimal("25.00"), 20, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(existente));
        when(productoRepository.existePorNombre("Mouse Pro")).thenReturn(Mono.just(false));
        when(productoRepository.guardar(any(Producto.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(actualizarProductoUseCase.ejecutar(1L, "Mouse Pro", Categoria.ELECTRONICA, new BigDecimal("45.00")))
                .expectNextMatches(p -> p.getNombre().equals("Mouse Pro") && p.getPrecio().compareTo(new BigDecimal("45.00")) == 0)
                .verifyComplete();

        verify(productoRepository).existePorNombre("Mouse Pro");
        verify(productoRepository).guardar(any(Producto.class));
    }

    @Test
    void deberiaActualizarSinValidarDuplicadoCuandoNombreNoCambia() {
        Producto existente = new Producto(1L, "Mouse", Categoria.ELECTRONICA, new BigDecimal("25.00"), 20, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(existente));
        when(productoRepository.guardar(any(Producto.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(actualizarProductoUseCase.ejecutar(1L, "mouse", Categoria.ELECTRONICA, new BigDecimal("30.00")))
                .expectNextMatches(p -> p.getPrecio().compareTo(new BigDecimal("30.00")) == 0)
                .verifyComplete();

        verify(productoRepository, never()).existePorNombre(anyString());
        verify(productoRepository).guardar(any(Producto.class));
    }

    @Test
    void deberiaFallarCuandoNuevoNombreYaExiste() {
        Producto existente = new Producto(1L, "Mouse", Categoria.ELECTRONICA, new BigDecimal("25.00"), 20, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(existente));
        when(productoRepository.existePorNombre("Teclado")).thenReturn(Mono.just(true));

        StepVerifier.create(actualizarProductoUseCase.ejecutar(1L, "Teclado", Categoria.ELECTRONICA, new BigDecimal("45.00")))
                .expectErrorMatches(ex -> ex instanceof ProductoDuplicadoException
                        && PRODUCTO_DUPLICADO.equals(ex.getMessage()))
                .verify();

        verify(productoRepository).existePorNombre("Teclado");
        verify(productoRepository, never()).guardar(any(Producto.class));
    }

    @Test
    void deberiaFallarSiProductoNoExiste() {
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.empty());

        StepVerifier.create(actualizarProductoUseCase.ejecutar(1L, "Mouse Pro", Categoria.ELECTRONICA, new BigDecimal("45.00")))
                .expectError(ProductoNotFoundException.class)
                .verify();

        verify(productoRepository, never()).existePorNombre(anyString());
        verify(productoRepository, never()).guardar(any(Producto.class));
    }

    @Test
    void deberiaFallarSiDatosActualizadosSonInvalidos() {
        Producto existente = new Producto(1L, "Mouse", Categoria.ELECTRONICA, new BigDecimal("25.00"), 20, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(existente));

        StepVerifier.create(actualizarProductoUseCase.ejecutar(1L, "", Categoria.ELECTRONICA, new BigDecimal("45.00")))
                .expectError(InvalidProductoException.class)
                .verify();

        verify(productoRepository, never()).existePorNombre(anyString());
        verify(productoRepository, never()).guardar(any(Producto.class));
    }
}