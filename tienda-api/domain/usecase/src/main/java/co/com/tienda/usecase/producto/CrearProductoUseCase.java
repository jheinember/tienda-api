package co.com.tienda.usecase.producto;

import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public class CrearProductoUseCase {

    private final ProductoRepository productoRepository;

    public CrearProductoUseCase(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public Mono<Producto> ejecutar(String nombre, Categoria categoria, BigDecimal precio, int stock) {
        return Mono.fromCallable(() -> Producto.crear(nombre, categoria, precio, stock))
                .flatMap(productoRepository::guardar);
    }
}