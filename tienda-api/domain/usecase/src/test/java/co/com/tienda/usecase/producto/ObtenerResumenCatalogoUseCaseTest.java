package co.com.tienda.usecase.producto;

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

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ObtenerResumenCatalogoUseCaseTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ObtenerResumenCatalogoUseCase obtenerResumenCatalogoUseCase;

    @Test
    void deberiaCalcularResumenCorrectamente() {
        Producto p1 = new Producto(1L, "A", Categoria.ELECTRONICA, new BigDecimal("100.00"), 2, true);
        Producto p2 = new Producto(2L, "B", Categoria.HOGAR, new BigDecimal("50.00"), 4, true);
        when(productoRepository.listarActivos()).thenReturn(Flux.just(p1, p2));

        StepVerifier.create(obtenerResumenCatalogoUseCase.obtener())
                .expectNextMatches(res -> res.totalProductosActivos() == 2
                        && res.totalUnidadesEnStock() == 6
                        && res.valorTotalInventario().compareTo(new BigDecimal("400.00")) == 0
                        && res.productosPorCategoria().get(Categoria.ELECTRONICA) == 1L
                        && res.productosPorCategoria().get(Categoria.HOGAR) == 1L)
                .verifyComplete();
    }

    @Test
    void deberiaRetornarResumenVacioCuandoNoHayProductos() {
        when(productoRepository.listarActivos()).thenReturn(Flux.empty());

        StepVerifier.create(obtenerResumenCatalogoUseCase.obtener())
                .expectNextMatches(res -> res.totalProductosActivos() == 0
                        && res.totalUnidadesEnStock() == 0
                        && res.valorTotalInventario().compareTo(BigDecimal.ZERO) == 0
                        && res.productosPorCategoria().isEmpty())
                .verifyComplete();
    }
}