package co.com.tienda.usecase.producto;

import co.com.tienda.model.exceptions.producto.InvalidProductoException;
import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;

import static co.com.tienda.model.constants.BusinessErrorMessage.PRECIO_MAXIMO_INVALIDO;

public class ListarProductosUseCase {

    private final ProductoRepository productoRepository;

    public ListarProductosUseCase(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public Flux<Producto> listar(Categoria categoria, BigDecimal precioMax) {
        if (precioMax != null && precioMax.compareTo(BigDecimal.ZERO) <= 0) {
            return Flux.error(new InvalidProductoException(PRECIO_MAXIMO_INVALIDO));
        }

        return productoRepository.listarActivos()
                .filter(producto -> coincideFiltros(producto, categoria, precioMax));
    }

    private boolean coincideFiltros(Producto producto, Categoria categoria, BigDecimal precioMax) {
        boolean mismaCategoria = (categoria == null || producto.getCategoria() == categoria);
        boolean dentroDePrecio = (precioMax == null || producto.getPrecio().compareTo(precioMax) <= 0);
        return mismaCategoria && dentroDePrecio;
    }
}