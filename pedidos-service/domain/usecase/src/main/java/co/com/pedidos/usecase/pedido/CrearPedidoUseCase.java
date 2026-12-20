package co.com.pedidos.usecase.pedido;

import co.com.pedidos.model.constants.BusinessErrorMessage;
import co.com.pedidos.model.exceptions.pedido.InvalidPedidoException;
import co.com.pedidos.model.exceptions.pedido.ProductoNoEncontradoException;
import co.com.pedidos.model.exceptions.pedido.StockInsuficienteException;
import co.com.pedidos.model.pedido.ItemPedidoSolicitud;
import co.com.pedidos.model.pedido.Pedido;
import co.com.pedidos.model.pedido.PedidoItem;
import co.com.pedidos.model.pedido.gateways.PedidoRepository;
import co.com.pedidos.model.pedido.gateways.ProductoGateway;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CrearPedidoUseCase {

    private final PedidoRepository pedidoRepository;
    private final ProductoGateway productoGateway;

    public CrearPedidoUseCase(PedidoRepository pedidoRepository, ProductoGateway productoGateway) {
        this.pedidoRepository = pedidoRepository;
        this.productoGateway = productoGateway;
    }

    public Mono<Pedido> ejecutar(String clienteEmail, List<ItemPedidoSolicitud> solicitudes) {
        return Mono.defer(() -> {
            if (clienteEmail == null || clienteEmail.isBlank()) {
                return Mono.error(new InvalidPedidoException(BusinessErrorMessage.EMAIL_OBLIGATORIO));
            }
            if (solicitudes == null || solicitudes.isEmpty()) {
                return Mono.error(new InvalidPedidoException(BusinessErrorMessage.ITEMS_REQUERIDOS));
            }

            List<ItemPedidoSolicitud> consolidadas = consolidarSolicitudes(solicitudes);

            return Flux.fromIterable(consolidadas)
                    .concatMap(this::validarYConstruirItem)
                    .collectList()
                    .map(items -> Pedido.crear(clienteEmail, items))
                    .flatMap(pedido -> descontarYGuardar(pedido, consolidadas));
        });
    }

    private List<ItemPedidoSolicitud> consolidarSolicitudes(List<ItemPedidoSolicitud> solicitudes) {
        Map<Long, Integer> cantidadesPorProducto = new LinkedHashMap<>();
        for (ItemPedidoSolicitud item : solicitudes) {
            if (item == null || item.productoId() == null || item.productoId() <= 0) {
                throw new InvalidPedidoException(BusinessErrorMessage.PRODUCTO_ID_INVALIDO);
            }
            if (item.cantidad() == null || item.cantidad() <= 0) {
                throw new InvalidPedidoException(BusinessErrorMessage.CANTIDAD_INVALIDA);
            }
            cantidadesPorProducto.merge(item.productoId(), item.cantidad(), Integer::sum);
        }
        return cantidadesPorProducto.entrySet().stream()
                .map(entry -> new ItemPedidoSolicitud(entry.getKey(), entry.getValue()))
                .toList();
    }

    private Mono<PedidoItem> validarYConstruirItem(ItemPedidoSolicitud solicitud) {
        return productoGateway.obtenerPorId(solicitud.productoId())
                .switchIfEmpty(Mono.error(new ProductoNoEncontradoException(
                        BusinessErrorMessage.PRODUCTO_NO_ENCONTRADO + ": " + solicitud.productoId())))
                .flatMap(producto -> {
                    if (producto.stock() == null || producto.stock() < solicitud.cantidad()) {
                        return Mono.error(new StockInsuficienteException(
                                BusinessErrorMessage.STOCK_INSUFICIENTE + ": " + producto.nombre()
                                        + " (disponible: " + producto.stock()
                                        + ", solicitado: " + solicitud.cantidad() + ")"
                        ));
                    }
                    return Mono.just(PedidoItem.crear(
                            producto.id(),
                            producto.nombre(),
                            producto.precio(),
                            solicitud.cantidad()
                    ));
                });
    }

    private Mono<Pedido> descontarYGuardar(Pedido pedido, List<ItemPedidoSolicitud> consolidadas) {
        List<ItemPedidoSolicitud> descontados = Collections.synchronizedList(new ArrayList<>());
        return Flux.fromIterable(consolidadas)
                .concatMap(item -> productoGateway.descontarStock(item.productoId(), item.cantidad())
                        .then(Mono.fromRunnable(() -> descontados.add(item))))
                .then(Mono.defer(() -> pedidoRepository.guardar(pedido)))
                .onErrorResume(error -> Mono.defer(() -> reponerStock(List.copyOf(descontados)))
                        .then(Mono.error(error)));
    }

    private Mono<Void> reponerStock(List<ItemPedidoSolicitud> descontados) {
        return Flux.fromIterable(descontados)
                .concatMap(item -> productoGateway.reponerStock(item.productoId(), item.cantidad())
                        .onErrorResume(ex -> Mono.empty()))
                .then();
    }
}