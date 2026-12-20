package co.com.pedidos.model.pedido;

import co.com.pedidos.model.constants.BusinessErrorMessage;
import co.com.pedidos.model.exceptions.pedido.InvalidPedidoException;

import java.math.BigDecimal;

public class PedidoItem {

    private final Long id;
    private final Long pedidoId;
    private final Long productoId;
    private final String nombreProducto;
    private final BigDecimal precioUnitario;
    private final Integer cantidad;
    private final BigDecimal subtotal;

    private PedidoItem(Long id,
                       Long pedidoId,
                       Long productoId,
                       String nombreProducto,
                       BigDecimal precioUnitario,
                       Integer cantidad,
                       BigDecimal subtotal) {
        this.id = id;
        this.pedidoId = pedidoId;
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
        this.subtotal = subtotal;
    }

    public static PedidoItem crear(Long productoId,
                                   String nombreProducto,
                                   BigDecimal precioUnitario,
                                   Integer cantidad) {
        if (productoId == null || productoId <= 0) {
            throw new InvalidPedidoException(BusinessErrorMessage.PRODUCTO_ID_INVALIDO);
        }
        if (nombreProducto == null || nombreProducto.isBlank()) {
            throw new InvalidPedidoException(BusinessErrorMessage.NOMBRE_PRODUCTO_INVALIDO);
        }
        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPedidoException(BusinessErrorMessage.PRECIO_INVALIDO);
        }
        if (cantidad == null || cantidad <= 0) {
            throw new InvalidPedidoException(BusinessErrorMessage.CANTIDAD_INVALIDA);
        }
        BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        return new PedidoItem(null, null, productoId, nombreProducto.trim(), precioUnitario, cantidad, subtotal);
    }

    public static PedidoItem reconstruir(Long id,
                                         Long pedidoId,
                                         Long productoId,
                                         String nombreProducto,
                                         BigDecimal precioUnitario,
                                         Integer cantidad,
                                         BigDecimal subtotal) {
        return new PedidoItem(id, pedidoId, productoId, nombreProducto, precioUnitario, cantidad, subtotal);
    }

    public Long getId() {
        return id;
    }

    public Long getPedidoId() {
        return pedidoId;
    }

    public Long getProductoId() {
        return productoId;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}