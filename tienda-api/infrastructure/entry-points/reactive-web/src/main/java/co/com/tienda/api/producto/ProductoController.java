package co.com.tienda.api.producto;

import co.com.tienda.api.producto.dto.ActualizarProductoRequest;
import co.com.tienda.api.producto.dto.CrearProductoRequest;
import co.com.tienda.api.producto.dto.MovimientoStockRequest;
import co.com.tienda.api.producto.dto.ProductoResponse;
import co.com.tienda.api.producto.mapper.ProductoMapper;
import co.com.tienda.model.producto.Categoria;
import co.com.tienda.model.producto.CotizacionProducto;
import co.com.tienda.model.producto.ResumenCatalogo;
import co.com.tienda.model.producto.descuento.TipoDescuento;
import co.com.tienda.usecase.producto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.net.URI;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final CrearProductoUseCase crearProductoUseCase;
    private final ObtenerProductoUseCase obtenerProductoUseCase;
    private final ListarProductosUseCase listarProductosUseCase;
    private final ObtenerResumenCatalogoUseCase obtenerResumenCatalogoUseCase;
    private final GestionarStockUseCase gestionarStockUseCase;
    private final ActualizarProductoUseCase actualizarProductoUseCase;
    private final EliminarProductoUseCase eliminarProductoUseCase;
    private final CotizarProductoUseCase cotizarProductoUseCase;
    private final ProductoMapper mapper;

    public ProductoController(CrearProductoUseCase crearProductoUseCase,
                              ObtenerProductoUseCase obtenerProductoUseCase,
                              ListarProductosUseCase listarProductosUseCase,
                              ObtenerResumenCatalogoUseCase obtenerResumenCatalogoUseCase,
                              GestionarStockUseCase gestionarStockUseCase,
                              ActualizarProductoUseCase actualizarProductoUseCase,
                              EliminarProductoUseCase eliminarProductoUseCase,
                              CotizarProductoUseCase cotizarProductoUseCase,
                              ProductoMapper mapper) {
        this.crearProductoUseCase = crearProductoUseCase;
        this.obtenerProductoUseCase = obtenerProductoUseCase;
        this.listarProductosUseCase = listarProductosUseCase;
        this.obtenerResumenCatalogoUseCase = obtenerResumenCatalogoUseCase;
        this.gestionarStockUseCase = gestionarStockUseCase;
        this.actualizarProductoUseCase = actualizarProductoUseCase;
        this.eliminarProductoUseCase = eliminarProductoUseCase;
        this.cotizarProductoUseCase = cotizarProductoUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<ResponseEntity<ProductoResponse>> crear(@Valid @RequestBody CrearProductoRequest request) {
        return crearProductoUseCase
                .ejecutar(request.nombre(), request.categoria(), request.precio(), request.stock())
                .map(creado -> ResponseEntity
                        .created(URI.create("/api/productos/" + creado.getId()))
                        .body(mapper.toResponse(creado)));
    }

    @GetMapping("/{id}")
    public Mono<ProductoResponse> obtener(@PathVariable Long id) {
        return obtenerProductoUseCase.ejecutar(id).map(mapper::toResponse);
    }

    @GetMapping
    public Flux<ProductoResponse> listar(
            @RequestParam(required = false) Categoria categoria,
            @RequestParam(required = false) BigDecimal precioMax) {
        return listarProductosUseCase.listar(categoria, precioMax)
                .map(mapper::toResponse);
    }

    @GetMapping("/resumen")
    public Mono<ResumenCatalogo> obtenerResumen() {
        return obtenerResumenCatalogoUseCase.obtener();
    }

    @GetMapping("/{id}/cotizar")
    public Mono<CotizacionProducto> cotizar(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "NINGUNO") TipoDescuento descuento) {
        return cotizarProductoUseCase.ejecutar(id, descuento);
    }

    @PutMapping("/{id}")
    public Mono<ProductoResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarProductoRequest request) {
        return actualizarProductoUseCase
                .ejecutar(id, request.nombre(), request.categoria(), request.precio())
                .map(mapper::toResponse);
    }

    @PatchMapping("/{id}/descontar-stock")
    public Mono<ProductoResponse> descontarStock(
            @PathVariable Long id,
            @Valid @RequestBody MovimientoStockRequest request) {
        return gestionarStockUseCase.descontar(id, request.cantidad())
                .map(mapper::toResponse);
    }

    @PatchMapping("/{id}/reponer-stock")
    public Mono<ProductoResponse> reponerStock(
            @PathVariable Long id,
            @Valid @RequestBody MovimientoStockRequest request) {
        return gestionarStockUseCase.reponer(id, request.cantidad())
                .map(mapper::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> eliminar(@PathVariable Long id) {
        return eliminarProductoUseCase.ejecutar(id);
    }
}