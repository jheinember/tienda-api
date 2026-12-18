package co.com.tienda.usecase.producto;

import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.Producto;
import co.com.tienda.model.producto.ResumenCatalogo;
import co.com.tienda.model.producto.gateways.ProductoRepository;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ObtenerResumenCatalogoUseCase {

    private final ProductoRepository productoRepository;

    public ObtenerResumenCatalogoUseCase(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public Mono<ResumenCatalogo> obtener() {
        return productoRepository.listarActivos()
                .collectList()
                .map(this::construirResumen);
    }

    private ResumenCatalogo construirResumen(List<Producto> productos) {
        long totalProductos = productos.size();

        long totalUnidades = productos.stream()
                .mapToLong(Producto::getStock)
                .sum();

        BigDecimal valorTotal = productos.stream()
                .map(p -> p.getPrecio().multiply(BigDecimal.valueOf(p.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        Map<Categoria, Long> porCategoria = productos.stream()
                .collect(Collectors.groupingBy(Producto::getCategoria, Collectors.counting()));

        return new ResumenCatalogo(totalProductos, totalUnidades, valorTotal, porCategoria);
    }
}