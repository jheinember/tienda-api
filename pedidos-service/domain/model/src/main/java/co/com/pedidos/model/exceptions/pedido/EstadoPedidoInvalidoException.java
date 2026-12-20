package co.com.pedidos.model.exceptions.pedido;

import co.com.pedidos.model.exceptions.ConflictException;

public class EstadoPedidoInvalidoException extends ConflictException {
    public EstadoPedidoInvalidoException(String message) {
        super(message);
    }
}