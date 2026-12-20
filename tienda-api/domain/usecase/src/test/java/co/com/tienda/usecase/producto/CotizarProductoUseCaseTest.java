package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.ProductoNotFoundException;
import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.descuento.TipoDescuento;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CotizarProductoUseCaseTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private CotizarProductoUseCase cotizarProductoUseCase;

    @Test
    void deberiaCotizarProductoConDescuento() {
        Producto producto = new Producto(1L, "Tablet", Categoria.ELECTRONICA, new BigDecimal("200.00"), 8, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(producto));

        StepVerifier.create(cotizarProductoUseCase.ejecutar(1L, TipoDescuento.NINGUNO))
                .expectNextMatches(cot -> cot.precioFinal().compareTo(new BigDecimal("200.00")) == 0)
                .verifyComplete();
    }

    @Test
    void deberiaUsarNingunoCuandoTipoDescuentoEsNulo() {
        Producto producto = new Producto(1L, "Tablet", Categoria.ELECTRONICA, new BigDecimal("200.00"), 8, true);
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.just(producto));

        StepVerifier.create(cotizarProductoUseCase.ejecutar(1L, null))
                .expectNextMatches(cot -> cot.precioFinal().compareTo(new BigDecimal("200.00")) == 0)
                .verifyComplete();
    }

    @Test
    void deberiaFallarSiProductoNoExiste() {
        when(productoRepository.buscarPorId(1L)).thenReturn(Mono.empty());

        StepVerifier.create(cotizarProductoUseCase.ejecutar(1L, TipoDescuento.NINGUNO))
                .expectError(ProductoNotFoundException.class)
                .verify();
    }
}