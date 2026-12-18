package co.com.tienda.model.producto;

import co.com.tienda.model.exceptions.producto.InvalidProductoException;
import co.com.tienda.model.exceptions.producto.StockInsuficienteException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductoTest {

    @Test
    void deberiaCrearProductoValido() {
        Producto producto = Producto.crear("Camiseta", Categoria.ROPA, new BigDecimal("35.00"), 12);

        assertEquals("Camiseta", producto.getNombre());
        assertEquals(12, producto.getStock());
        assertTrue(producto.isActivo());
    }

    @Test
    void deberiaLanzarInvalidProductoExceptionSiStockInicialEsNegativo() {
        assertThrows(InvalidProductoException.class,
                () -> Producto.crear("Camiseta", Categoria.ROPA, new BigDecimal("35.00"), -1));
    }

    @Test
    void deberiaLanzarStockInsuficienteExceptionAlDescontarMasDeLoDisponible() {
        Producto producto = Producto.crear("Camiseta", Categoria.ROPA, new BigDecimal("35.00"), 3);

        assertThrows(StockInsuficienteException.class, () -> producto.descontarStock(5));
    }

    @Test
    void deberiaLanzarInvalidProductoExceptionAlReponerCantidadCero() {
        Producto producto = Producto.crear("Camiseta", Categoria.ROPA, new BigDecimal("35.00"), 3);

        assertThrows(InvalidProductoException.class, () -> producto.reponerStock(0));
    }
}