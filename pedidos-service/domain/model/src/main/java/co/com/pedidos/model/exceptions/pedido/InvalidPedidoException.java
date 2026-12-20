package co.com.pedidos.model.exceptions.pedido;

import co.com.pedidos.model.exceptions.BusinessException;

public class InvalidPedidoException extends BusinessException {
    public InvalidPedidoException(String message) {
        super(message);
    }
}