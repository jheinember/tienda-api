package co.com.tienda.api.producto;

import co.com.tienda.api.producto.mapper.ProductoMapper;
import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.CotizacionProducto;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.ResumenCatalogo;
import co.com.tienda.model.producto.descuento.TipoDescuento;
import co.com.tienda.usecase.producto.ActualizarProductoUseCase;
import co.com.tienda.usecase.producto.CotizarProductoUseCase;
import co.com.tienda.usecase.producto.CrearProductoUseCase;
import co.com.tienda.usecase.producto.EliminarProductoUseCase;
import co.com.tienda.usecase.producto.GestionarStockUseCase;
import co.com.tienda.usecase.producto.ListarProductosUseCase;
import co.com.tienda.usecase.producto.ObtenerProductoUseCase;
import co.com.tienda.usecase.producto.ObtenerResumenCatalogoUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoControllerTest {

    @Mock
    private CrearProductoUseCase crearProductoUseCase;

    @Mock
    private ObtenerProductoUseCase obtenerProductoUseCase;

    @Mock
    private ListarProductosUseCase listarProductosUseCase;

    @Mock
    private ObtenerResumenCatalogoUseCase obtenerResumenCatalogoUseCase;

    @Mock
    private GestionarStockUseCase gestionarStockUseCase;

    @Mock
    private ActualizarProductoUseCase actualizarProductoUseCase;

    @Mock
    private EliminarProductoUseCase eliminarProductoUseCase;

    @Mock
    private CotizarProductoUseCase cotizarProductoUseCase;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        ProductoMapper mapper = Mappers.getMapper(ProductoMapper.class);
        ProductoController controller = new ProductoController(
                crearProductoUseCase,
                obtenerProductoUseCase,
                listarProductosUseCase,
                obtenerResumenCatalogoUseCase,
                gestionarStockUseCase,
                actualizarProductoUseCase,
                eliminarProductoUseCase,
                cotizarProductoUseCase,
                mapper
        );
        webTestClient = WebTestClient.bindToController(controller)
                .configureClient()
                .responseTimeout(Duration.ofSeconds(15))
                .build();
    }

    @Test
    void deberiaCrearProductoYRetornar201ConLocation() {
        Producto creado = Producto.buscarPorId(
                10L, "Teclado Mecánico", Categoria.ELECTRONICA, new BigDecimal("150.00"), 8, true);

        when(crearProductoUseCase.ejecutar(
                eq("Teclado Mecánico"), eq(Categoria.ELECTRONICA), eq(new BigDecimal("150.00")), eq(8)))
                .thenReturn(Mono.just(creado));

        String jsonBody = """
                {
                  "nombre": "Teclado Mecánico",
                  "categoria": "ELECTRONICA",
                  "precio": 150.00,
                  "stock": 8
                }
                """;

        webTestClient.post()
                .uri("/api/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(jsonBody)
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().valueEquals("Location", "/api/productos/10")
                .expectBody()
                .jsonPath("$.id").isEqualTo(10)
                .jsonPath("$.nombre").isEqualTo("Teclado Mecánico");
    }

    @Test
    void deberiaObtenerProductoPorId() {
        Producto producto = Producto.buscarPorId(
                7L, "Monitor", Categoria.ELECTRONICA, new BigDecimal("300.00"), 5, true);

        when(obtenerProductoUseCase.ejecutar(7L)).thenReturn(Mono.just(producto));

        webTestClient.get()
                .uri("/api/productos/7")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(7)
                .jsonPath("$.nombre").isEqualTo("Monitor");
    }

    @Test
    void deberiaListarProductosSinFiltros() {
        Producto p1 = Producto.buscarPorId(1L, "Teclado", Categoria.ELECTRONICA, new BigDecimal("150.00"), 10, true);
        Producto p2 = Producto.buscarPorId(2L, "Monitor", Categoria.ELECTRONICA, new BigDecimal("300.00"), 5, true);

        when(listarProductosUseCase.listar(isNull(), isNull())).thenReturn(Flux.just(p1, p2));

        webTestClient.get()
                .uri("/api/productos")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].nombre").isEqualTo("Teclado")
                .jsonPath("$[1].nombre").isEqualTo("Monitor");
    }

    @Test
    void deberiaListarProductosConFiltrosDeCategoriaYPrecioMaximo() {
        Producto teclado = Producto.buscarPorId(1L, "Teclado", Categoria.ELECTRONICA, new BigDecimal("150.00"), 10, true);

        when(listarProductosUseCase.listar(eq(Categoria.ELECTRONICA), eq(new BigDecimal("200"))))
                .thenReturn(Flux.just(teclado));

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/productos")
                        .queryParam("categoria", "ELECTRONICA")
                        .queryParam("precioMax", "200")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].nombre").isEqualTo("Teclado");

        verify(listarProductosUseCase).listar(Categoria.ELECTRONICA, new BigDecimal("200"));
    }

    @Test
    void deberiaObtenerResumenDelCatalogo() {
        ResumenCatalogo resumen = new ResumenCatalogo(
                3L,
                17L,
                new BigDecimal("2300.00"),
                Map.of(Categoria.ELECTRONICA, 2L, Categoria.ROPA, 1L)
        );

        when(obtenerResumenCatalogoUseCase.obtener()).thenReturn(Mono.just(resumen));

        webTestClient.get()
                .uri("/api/productos/resumen")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.totalProductosActivos").isEqualTo(3)
                .jsonPath("$.totalUnidadesEnStock").isEqualTo(17)
                .jsonPath("$.valorTotalInventario").isEqualTo(2300.00)
                .jsonPath("$.productosPorCategoria.ELECTRONICA").isEqualTo(2);
    }

    @Test
    void deberiaCotizarProductoConDescuento() {
        CotizacionProducto cotizacion = new CotizacionProducto(
                1L,
                "Teclado",
                new BigDecimal("100.00"),
                TipoDescuento.BLACK_FRIDAY_25,
                new BigDecimal("25.00"),
                new BigDecimal("75.00")
        );

        when(cotizarProductoUseCase.ejecutar(1L, TipoDescuento.BLACK_FRIDAY_25))
                .thenReturn(Mono.just(cotizacion));

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api/productos/1/cotizar")
                        .queryParam("descuento", "BLACK_FRIDAY_25")
                        .build())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.precioOriginal").isEqualTo(100.00)
                .jsonPath("$.ahorro").isEqualTo(25.00)
                .jsonPath("$.precioFinal").isEqualTo(75.00);
    }

    @Test
    void deberiaActualizarProducto() {
        Producto actualizado = Producto.buscarPorId(1L, "Teclado Pro", Categoria.ELECTRONICA, new BigDecimal("199.99"), 10, true);

        when(actualizarProductoUseCase.ejecutar(1L, "Teclado Pro", Categoria.ELECTRONICA, new BigDecimal("199.99")))
                .thenReturn(Mono.just(actualizado));

        webTestClient.put()
                .uri("/api/productos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {
                          "nombre": "Teclado Pro",
                          "categoria": "ELECTRONICA",
                          "precio": 199.99
                        }
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.nombre").isEqualTo("Teclado Pro")
                .jsonPath("$.precio").isEqualTo(199.99);
    }

    @Test
    void deberiaDescontarStockDeProducto() {
        Producto actualizado = Producto.buscarPorId(1L, "Teclado", Categoria.ELECTRONICA, new BigDecimal("150.00"), 7, true);

        when(gestionarStockUseCase.descontar(1L, 3)).thenReturn(Mono.just(actualizado));

        webTestClient.patch()
                .uri("/api/productos/1/descontar-stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"cantidad": 3}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.stock").isEqualTo(7);
    }

    @Test
    void deberiaReponerStockDeProducto() {
        Producto actualizado = Producto.buscarPorId(1L, "Teclado", Categoria.ELECTRONICA, new BigDecimal("150.00"), 15, true);

        when(gestionarStockUseCase.reponer(1L, 5)).thenReturn(Mono.just(actualizado));

        webTestClient.patch()
                .uri("/api/productos/1/reponer-stock")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"cantidad": 5}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.stock").isEqualTo(15);
    }

    @Test
    void deberiaEliminarProductoYRetornar204() {
        when(eliminarProductoUseCase.ejecutar(1L)).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/productos/1")
                .exchange()
                .expectStatus().isNoContent();
    }
}