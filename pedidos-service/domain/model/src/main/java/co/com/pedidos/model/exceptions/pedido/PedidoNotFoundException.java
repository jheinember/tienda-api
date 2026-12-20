package co.com.pedidos.model.exceptions.pedido;

import co.com.pedidos.model.exceptions.NotFoundException;

public class PedidoNotFoundException extends NotFoundException {
    public PedidoNotFoundException(String message) {
        super(message);
    }
}