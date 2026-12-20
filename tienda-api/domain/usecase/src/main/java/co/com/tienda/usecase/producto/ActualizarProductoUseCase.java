package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.ProductoDuplicadoException;
import co.com.tienda.model.exceptions.producto.ProductoNotFoundException;
import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

import static co.com.tienda.model.constants.BusinessErrorMessage.PRODUCTO_DUPLICADO;
import static co.com.tienda.model.constants.BusinessErrorMessage.PRODUCTO_NO_ENCONTRADO;

public class ActualizarProductoUseCase {

    private final ProductoRepository productoRepository;

    public ActualizarProductoUseCase(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public Mono<Producto> ejecutar(Long id, String nombre, Categoria categoria, BigDecimal precio) {
        return productoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(() -> new ProductoNotFoundException(PRODUCTO_NO_ENCONTRADO + " (ID: " + id + ")")))
                .flatMap(producto -> validarYActualizar(producto, nombre, categoria, precio))
                .flatMap(productoRepository::guardar);
    }

    private Mono<Producto> validarYActualizar(Producto producto, String nombre, Categoria categoria, BigDecimal precio) {
        String nombreAnterior = producto.getNombre();
        return Mono.fromCallable(() -> producto.actualizarDatos(nombre, categoria, precio))
                .flatMap(actualizado -> validarNombreNoDuplicado(actualizado, nombreAnterior));
    }

    private Mono<Producto> validarNombreNoDuplicado(Producto producto, String nombreAnterior) {
        if (producto.getNombre().equalsIgnoreCase(nombreAnterior)) {
            return Mono.just(producto);
        }
        return productoRepository.existePorNombre(producto.getNombre())
                .filter(existe -> !existe)
                .switchIfEmpty(Mono.error(() -> new ProductoDuplicadoException(PRODUCTO_DUPLICADO)))
                .thenReturn(producto);
    }
}