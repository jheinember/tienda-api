package co.com.tienda.r2dbc.producto;


import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@DataR2dbcTest
@ContextConfiguration(classes = ProductoRepositoryAdapterIT.TestConfig.class)
class ProductoRepositoryAdapterIT {

    @EnableAutoConfiguration
    @Import({ProductoRepositoryAdapter.class, co.com.tienda.r2dbc.producto.mapper.ProductoDataMapperImpl.class})
    static class TestConfig {
    }

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("tienda_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configurarR2dbc(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () -> String.format(
                "r2dbc:postgresql://%s:%d/%s",
                postgres.getHost(),
                postgres.getFirstMappedPort(),
                postgres.getDatabaseName()
        ));
        registry.add("spring.r2dbc.username", postgres::getUsername);
        registry.add("spring.r2dbc.password", postgres::getPassword);
    }

    @Autowired
    private ProductoRepositoryAdapter adapter;

    @Autowired
    private DatabaseClient databaseClient;

    @BeforeEach
    void prepararTabla() {
        databaseClient.sql("""
                CREATE TABLE IF NOT EXISTS productos (
                    id        BIGSERIAL PRIMARY KEY,
                    nombre    VARCHAR(120)   NOT NULL,
                    categoria VARCHAR(60),
                    precio    DECIMAL(12, 2) NOT NULL,
                    stock     INT            NOT NULL,
                    activo    BOOLEAN        NOT NULL
                );
                TRUNCATE TABLE productos RESTART IDENTITY;
                """)
                .fetch()
                .rowsUpdated()
                .block();
    }

    @Test
    void deberiaGuardarYBuscarProductoActivoEnPostgresReal() {
        Producto nuevo = Producto.crear("Laptop Gamer", Categoria.ELECTRONICA, new BigDecimal("1500.00"), 5);

        StepVerifier.create(
                        adapter.guardar(nuevo)
                                .flatMap(guardado -> adapter.buscarPorId(guardado.getId()))
                )
                .assertNext(encontrado -> {
                    assertNotNull(encontrado.getId());
                    assertEquals("Laptop Gamer", encontrado.getNombre());
                    assertEquals(Categoria.ELECTRONICA, encontrado.getCategoria());
                    assertEquals(0, new BigDecimal("1500.00").compareTo(encontrado.getPrecio()));
                    assertEquals(5, encontrado.getStock());
                    assertTrue(encontrado.isActivo());
                })
                .verifyComplete();
    }

    @Test
    void noDeberiaRetornarProductoDesactivadoEnBuscarPorIdNiListarActivos() {
        Producto nuevo = Producto.crear("Mouse Inalámbrico", Categoria.ELECTRONICA, new BigDecimal("45.00"), 10);

        StepVerifier.create(
                        adapter.guardar(nuevo)
                                .flatMap(guardado -> {
                                    guardado.desactivar();
                                    return adapter.guardar(guardado);
                                })
                                .flatMap(desactivado -> adapter.buscarPorId(desactivado.getId()))
                )
                .verifyComplete();

        StepVerifier.create(adapter.listarActivos())
                .verifyComplete();
    }
}