package co.com.pedidos.model.pedido;

import co.com.pedidos.model.constants.BusinessErrorMessage;
import co.com.pedidos.model.exceptions.pedido.EstadoPedidoInvalidoException;
import co.com.pedidos.model.exceptions.pedido.InvalidPedidoException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Pedido {

    private final Long id;
    private final String clienteEmail;
    private final EstadoPedido estado;
    private final BigDecimal total;
    private final List<PedidoItem> items;
    private final LocalDateTime fechaCreacion;
    private final LocalDateTime fechaActualizacion;

    private Pedido(Long id,
                   String clienteEmail,
                   EstadoPedido estado,
                   BigDecimal total,
                   List<PedidoItem> items,
                   LocalDateTime fechaCreacion,
                   LocalDateTime fechaActualizacion) {
        this.id = id;
        this.clienteEmail = clienteEmail;
        this.estado = estado;
        this.total = total;
        this.items = items == null ? List.of() : List.copyOf(items);
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
    }

    public static Pedido crear(String clienteEmail, List<PedidoItem> items) {
        if (clienteEmail == null || clienteEmail.isBlank()) {
            throw new InvalidPedidoException(BusinessErrorMessage.EMAIL_OBLIGATORIO);
        }
        String emailNormalizado = clienteEmail.trim();
        if (!emailNormalizado.contains("@")) {
            throw new InvalidPedidoException(BusinessErrorMessage.EMAIL_INVALIDO);
        }
        if (items == null || items.isEmpty()) {
            throw new InvalidPedidoException(BusinessErrorMessage.ITEMS_REQUERIDOS);
        }
        BigDecimal total = items.stream()
                .map(PedidoItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDateTime ahora = LocalDateTime.now();
        return new Pedido(null, emailNormalizado, EstadoPedido.PENDIENTE, total, items, ahora, ahora);
    }

    public static Pedido reconstruir(Long id,
                                     String clienteEmail,
                                     EstadoPedido estado,
                                     BigDecimal total,
                                     List<PedidoItem> items,
                                     LocalDateTime fechaCreacion,
                                     LocalDateTime fechaActualizacion) {
        return new Pedido(id, clienteEmail, estado, total, items, fechaCreacion, fechaActualizacion);
    }

    public Pedido cambiarEstado(EstadoPedido nuevoEstado) {
        if (nuevoEstado == null) {
            throw new InvalidPedidoException(BusinessErrorMessage.ESTADO_OBLIGATORIO);
        }
        if (!this.estado.puedeTransicionarA(nuevoEstado)) {
            throw new EstadoPedidoInvalidoException(
                    BusinessErrorMessage.TRANSICION_ESTADO_INVALIDA
                            + ": no se puede pasar de " + this.estado + " a " + nuevoEstado
            );
        }
        return new Pedido(
                this.id,
                this.clienteEmail,
                nuevoEstado,
                this.total,
                this.items,
                this.fechaCreacion,
                LocalDateTime.now()
        );
    }

    public Long getId() {
        return id;
    }

    public String getClienteEmail() {
        return clienteEmail;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public List<PedidoItem> getItems() {
        return items;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
}