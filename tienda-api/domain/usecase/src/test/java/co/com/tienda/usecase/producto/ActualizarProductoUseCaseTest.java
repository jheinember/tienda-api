package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.InvalidProductoException;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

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
        when(productoRepository.guardar(any(Producto.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

        StepVerifier.create(actualizarProductoUseCase.ejecutar(1L, "Mouse Pro", Categoria.ELECTRONICA, new BigDecimal("45.00")))
                .expectNextMatches(p -> p.getNombre().equals("Mouse Pro") && p.getPrecio().compareTo(new BigDecimal("45.00")) == 0)
                .verifyComplete();
    }

    @Test
    void deberiaFallarSiProductoNoExiste() {
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.empty());

        StepVerifier.create(actualizarProductoUseCase.ejecutar(1L, "Mouse Pro", Categoria.ELECTRONICA, new BigDecimal("45.00")))
                .expectError(ProductoNotFoundException.class)
                .verify();
    }

    @Test
    void deberiaFallarSiDatosActualizadosSonInvalidos() {
        Producto existente = new Producto(1L, "Mouse", Categoria.ELECTRONICA, new BigDecimal("25.00"), 20, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(existente));

        StepVerifier.create(actualizarProductoUseCase.ejecutar(1L, "", Categoria.ELECTRONICA, new BigDecimal("45.00")))
                .expectError(InvalidProductoException.class)
                .verify();
    }
}