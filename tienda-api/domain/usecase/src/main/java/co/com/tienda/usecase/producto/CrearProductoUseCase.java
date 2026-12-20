package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.ProductoDuplicadoException;
import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

import static co.com.tienda.model.constants.BusinessErrorMessage.PRODUCTO_DUPLICADO;

public class CrearProductoUseCase {

    private final ProductoRepository productoRepository;

    public CrearProductoUseCase(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public Mono<Producto> ejecutar(String nombre, Categoria categoria, BigDecimal precio, int stock) {
        return Mono.fromCallable(() -> Producto.crear(nombre, categoria, precio, stock))
                .flatMap(this::validarNombreNoDuplicado)
                .flatMap(productoRepository::guardar);
    }

    private Mono<Producto> validarNombreNoDuplicado(Producto producto) {
        return productoRepository.existePorNombre(producto.getNombre())
                .filter(existe -> !existe)
                .switchIfEmpty(Mono.error(() -> new ProductoDuplicadoException(PRODUCTO_DUPLICADO)))
                .thenReturn(producto);
    }
}